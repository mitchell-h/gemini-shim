package io.littlehorse.geminishim.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiTaskRequest {

    // Authentication
    private String apiKey;

    // Optional project ID if using vertex instead of standard gemini developer API
    private String projectId;
    private String location;

    // Target model (e.g., "gemini-2.5-flash")
    private String model;

    // The raw JSON tree representing the GenerateContentRequest body
    // This allows users to pass anything Gemini supports (system instructions, tools, etc.)
    private JsonNode requestPayload;

    public GeminiTaskRequest() {
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public JsonNode getRequestPayload() {
        return requestPayload;
    }

    public void setRequestPayload(JsonNode requestPayload) {
        this.requestPayload = requestPayload;
    }
}
