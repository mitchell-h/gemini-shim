package io.littlehorse.geminishim.model;

import com.fasterxml.jackson.databind.JsonNode;

public class GeminiTaskResponse {

    // Expose the raw json output from Gemini so the user can parse what they need
    private JsonNode responsePayload;

    public GeminiTaskResponse() {
    }

    public GeminiTaskResponse(JsonNode responsePayload) {
        this.responsePayload = responsePayload;
    }

    public JsonNode getResponsePayload() {
        return responsePayload;
    }

    public void setResponsePayload(JsonNode responsePayload) {
        this.responsePayload = responsePayload;
    }
}
