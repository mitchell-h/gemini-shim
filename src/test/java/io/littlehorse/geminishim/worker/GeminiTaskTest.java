package io.littlehorse.geminishim.worker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import io.littlehorse.geminishim.model.GeminiTaskRequest;
import io.littlehorse.geminishim.model.GeminiTaskResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@WireMockTest(httpPort = 8089)
public class GeminiTaskTest {

  private final ObjectMapper mapper = new ObjectMapper();
  private final GeminiTask task = new GeminiTask();
  private String originalApiBase;

  @BeforeEach
  public void setup() {
    originalApiBase = GeminiTask.GEMINI_API_BASE;
    GeminiTask.GEMINI_API_BASE = "http://localhost:8089/v1beta/models/";
  }

  @AfterEach
  public void teardown() {
    GeminiTask.GEMINI_API_BASE = originalApiBase;
  }

  @Test
  public void testGeminiTaskRequestSerialization() throws Exception {
    String jsonPayload = """
        {
          "apiKey": "fake-api-key",
          "model": "gemini-2.5-flash",
          "requestPayload": {
            "contents": [{
              "parts":[{"text": "Explain quantum computing in one sentence"}]
            }]
          }
        }
        """;

    GeminiTaskRequest request = mapper.readValue(jsonPayload, GeminiTaskRequest.class);

    assertEquals("fake-api-key", request.getApiKey());
    assertEquals("gemini-2.5-flash", request.getModel());
    assertNotNull(request.getRequestPayload());

    String reserialized = mapper.writeValueAsString(request.getRequestPayload());
    String expected = """
        {"contents":[{"parts":[{"text":"Explain quantum computing in one sentence"}]}]}""";
    assertEquals(expected.trim(), reserialized);
  }

  @Test
  public void testGenerateContent_Success() throws Exception {
    String modelName = "gemini-2.5-flash";
    String apiKey = "my-test-key";

    String mockResponse = """
        {
          "candidates": [
            {
              "content": {
                "parts": [
                  {
                    "text": "This is a mock response from WireMock Gemini."
                  }
                ]
              }
            }
          ]
        }
        """;

    stubFor(post(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockResponse)));

    GeminiTaskRequest request = new GeminiTaskRequest();
    request.setApiKey(apiKey);
    request.setModel(modelName);
    ObjectNode payload = mapper.createObjectNode();
    payload.put("test", "data");
    request.setRequestPayload(payload);

    GeminiTaskResponse response = task.generateContent(request);

    assertNotNull(response);
    assertNotNull(response.getResponsePayload());
    assertEquals("This is a mock response from WireMock Gemini.",
        response.getResponsePayload().get("candidates").get(0).get("content").get("parts").get(0).get("text").asText());

    String expectedBody = """
        {"test":"data"}""";
    verify(postRequestedFor(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .withHeader("Content-Type", equalTo("application/json"))
        .withRequestBody(equalToJson(expectedBody.trim())));
  }

  @Test
  public void testGenerateContent_HttpError() {
    String modelName = "gemini-2.5-flash";
    String apiKey = "my-test-key";

    String errorResp = """
        {"error": "Bad Request"}""";
    stubFor(post(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .willReturn(aResponse()
            .withStatus(400)
            .withBody(errorResp.trim())));

    GeminiTaskRequest request = new GeminiTaskRequest();
    request.setApiKey(apiKey);
    request.setModel(modelName);
    request.setRequestPayload(mapper.createObjectNode());

    RuntimeException exception = assertThrows(RuntimeException.class, () -> task.generateContent(request));
    assertTrue(exception.getMessage().contains("Gemini API Error (400)"));
  }

  @Test
  public void testGenerateContent_MissingApiKey() {
    GeminiTaskRequest request = new GeminiTaskRequest();
    request.setModel("model");
    request.setRequestPayload(mapper.createObjectNode());

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> task.generateContent(request));
    assertEquals("API Key is required", ex.getMessage());
  }

  @Test
  public void testGenerateContent_MissingModel() {
    GeminiTaskRequest request = new GeminiTaskRequest();
    request.setApiKey("key");
    request.setRequestPayload(mapper.createObjectNode());

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> task.generateContent(request));
    assertEquals("Target Model is required (e.g., 'gemini-2.5-flash')", ex.getMessage());
  }

  @Test
  public void testGenerateContent_MissingPayload() {
    GeminiTaskRequest request = new GeminiTaskRequest();
    request.setApiKey("key");
    request.setModel("model");

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> task.generateContent(request));
    assertEquals("Request payload is required", ex.getMessage());
  }

  @Test
  public void testChatWithGemini_Success() {
    String modelName = "gemini-2.5-flash";
    String apiKey = "my-test-key";
    String prompt = "Hello Gemini";

    String mockResponse = """
        {
          "candidates": [
            {
              "content": {
                "parts": [
                  {
                    "text": "Hello User!"
                  }
                ]
              }
            }
          ]
        }
        """;

    stubFor(post(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockResponse)));

    String result = task.chatWithGemini(prompt, apiKey, modelName);

    assertEquals("Hello User!", result);

    verify(postRequestedFor(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .withRequestBody(matchingJsonPath("$.contents[0].parts[0].text", equalTo("Hello Gemini"))));
  }

  @Test
  public void testChatWithGemini_BlankModelFallback() {
    String apiKey = "my-test-key";
    String prompt = "Hello fallback";
    String expectedModel = "gemini-2.5-flash"; // Default fallback

    String mockResponse = """
        {
          "candidates": [ { "content": { "parts": [ { "text": "Fallback OK" } ] } } ]
        }
        """;

    stubFor(post(urlEqualTo("/v1beta/models/" + expectedModel + ":generateContent?key=" + apiKey))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockResponse.trim())));

    // Pass blank spaces for the model
    String result = task.chatWithGemini(prompt, apiKey, "   ");
    assertEquals("Fallback OK", result);
  }

  @Test
  public void testChatWithGemini_MalformedExtractionJson() {
    String modelName = "gemini-2.5-flash";
    String apiKey = "my-test-key";

    // 200 OK but entirely missing the 'candidates' array or 'parts' structure
    String mockResponse = """
        {
          "something_else": "Unexpected structure"
        }
        """;

    stubFor(post(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(mockResponse.trim())));

    String result = task.chatWithGemini("Fail please", apiKey, modelName);
    assertTrue(result.contains("Failed to parse text from Gemini response"));
  }

  @Test
  public void testGenerateContent_BlankCredentials() {
    GeminiTaskRequest request = new GeminiTaskRequest();

    request.setApiKey("   "); // Blank api
    request.setModel("model");
    request.setRequestPayload(mapper.createObjectNode());

    IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> task.generateContent(request));
    assertEquals("API Key is required", ex1.getMessage());

    request.setApiKey("valid");
    request.setModel("   "); // Blank model

    IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> task.generateContent(request));
    assertEquals("Target Model is required (e.g., 'gemini-2.5-flash')", ex2.getMessage());
  }

  @Test
  public void testGenerateContent_CompletelyMalformedGoogleResponse() {
    String modelName = "gemini-2.5-flash";
    String apiKey = "my-test-key";

    // Return absolute garbage that Jackson cannot parse
    stubFor(post(urlEqualTo("/v1beta/models/" + modelName + ":generateContent?key=" + apiKey))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("}{Not\\_JSON!::::")));

    GeminiTaskRequest request = new GeminiTaskRequest();
    request.setApiKey(apiKey);
    request.setModel(modelName);
    request.setRequestPayload(mapper.createObjectNode());

    RuntimeException exception = assertThrows(RuntimeException.class, () -> task.generateContent(request));
    assertTrue(exception.getMessage().contains("Failed to interact with Gemini API"),
        "Expected parse error wrapper message");
  }
}
