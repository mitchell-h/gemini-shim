package io.littlehorse.geminishim.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class GeminiTaskResponseTest {

    @Test
    public void testConstructorsAndGettersSetters() {
        GeminiTaskResponse emptyResponse = new GeminiTaskResponse();
        assertNull(emptyResponse.getResponsePayload());

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();
        node.put("status", "ok");

        GeminiTaskResponse populatedResponse = new GeminiTaskResponse(node);
        assertNotNull(populatedResponse.getResponsePayload());
        assertEquals("ok", populatedResponse.getResponsePayload().get("status").asText());

        emptyResponse.setResponsePayload(node);
        assertNotNull(emptyResponse.getResponsePayload());
        assertEquals("ok", emptyResponse.getResponsePayload().get("status").asText());
    }
}
