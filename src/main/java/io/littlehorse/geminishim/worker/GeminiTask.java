package io.littlehorse.geminishim.worker;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.littlehorse.geminishim.model.GeminiTaskRequest;
import io.littlehorse.geminishim.model.GeminiTaskResponse;
import io.littlehorse.sdk.worker.LHTaskMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Note: Using standard HTTP client to proxy JSON natively to the google genai REST API might be more flexible 
// than forcing Jackson JsonNode through the generated Java SDK models which often expect rigid typed objects. 
// Given the user wants to "use the data structure that Gemini expects and returns", passing raw JSON is safest.

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GeminiTask {
    private static final Logger log = LoggerFactory.getLogger(GeminiTask.class);
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    static String GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";

    @LHTaskMethod("generate-content")
    public GeminiTaskResponse generateContent(GeminiTaskRequest request) {
        if (request.getApiKey() == null || request.getApiKey().isBlank()) {
            throw new IllegalArgumentException("API Key is required");
        }
        if (request.getModel() == null || request.getModel().isBlank()) {
            throw new IllegalArgumentException("Target Model is required (e.g., 'gemini-2.5-flash')");
        }
        if (request.getRequestPayload() == null) {
            throw new IllegalArgumentException("Request payload is required");
        }

        try {
            // Construct the endpoint URL for the designated model
            // E.g.,
            // https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=YOUR_API_KEY
            String url = GEMINI_API_BASE + request.getModel() + ":generateContent?key=" + request.getApiKey();

            // Serialize the request payload provided by the user
            String requestBody = MAPPER.writeValueAsString(request.getRequestPayload());
            log.info("Sending request to Gemini Model: {}", request.getModel());

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            // Execute the request
            HttpResponse<String> response = HTTP_CLIENT.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            log.info("Received response from Gemini. Status code: {}", response.statusCode());

            // Parse the response back into a JsonNode so it matches the expected return
            // structure
            com.fasterxml.jackson.databind.JsonNode responseNode = MAPPER.readTree(response.body());

            if (response.statusCode() >= 400) {
                log.error("Error from Gemini API: {}", response.body());
                // One might choose to throw a RuntimeException here to fail the LH task
                // Or return it for the workflow to handle. We'll throw to triggerLH
                // retries/failure handling.
                throw new RuntimeException("Gemini API Error (" + response.statusCode() + "): " + response.body());
            }

            return new GeminiTaskResponse(responseNode);

        } catch (Exception e) {
            log.error("Failed to interact with Gemini API", e);
            throw new RuntimeException("Failed to interact with Gemini API: " + e.getMessage(), e);
        }
    }

    @LHTaskMethod("chat-with-gemini")
    public String chatWithGemini(
            String prompt,
            String apiKey,
            String model) {

        // Construct the raw Gemini payload structure expected by the API
        com.fasterxml.jackson.databind.node.ObjectNode root = MAPPER.createObjectNode();
        com.fasterxml.jackson.databind.node.ArrayNode contents = root.putArray("contents");
        com.fasterxml.jackson.databind.node.ObjectNode content = contents.addObject();
        com.fasterxml.jackson.databind.node.ArrayNode parts = content.putArray("parts");
        com.fasterxml.jackson.databind.node.ObjectNode part = parts.addObject();
        part.put("text", prompt);

        // Call the core generateContent task logic
        GeminiTaskRequest request = new GeminiTaskRequest();
        request.setApiKey(apiKey);
        request.setModel(model != null && !model.isBlank() ? model : "gemini-2.5-flash");
        request.setRequestPayload(root);

        GeminiTaskResponse response = generateContent(request);

        // Parse and return just the text for a simpler interface
        try {
            return response.getResponsePayload()
                    .get("candidates").get(0)
                    .get("content")
                    .get("parts").get(0)
                    .get("text").asText();
        } catch (Exception e) {
            log.error("Error extracting text from Gemini response", e);
            return "Failed to parse text from Gemini response: " + response.getResponsePayload().toString();
        }
    }
}
