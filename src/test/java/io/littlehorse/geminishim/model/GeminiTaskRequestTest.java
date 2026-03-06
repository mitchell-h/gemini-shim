package io.littlehorse.geminishim.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GeminiTaskRequestTest {

    @Test
    public void testGettersAndSetters() {
        GeminiTaskRequest request = new GeminiTaskRequest();

        assertNull(request.getApiKey());
        assertNull(request.getProjectId());
        assertNull(request.getLocation());
        assertNull(request.getModel());
        assertNull(request.getRequestPayload());

        request.setApiKey("test-key");
        request.setProjectId("test-project");
        request.setLocation("us-central1");
        request.setModel("gemini-pro");

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();
        node.put("foo", "bar");
        request.setRequestPayload(node);

        assertEquals("test-key", request.getApiKey());
        assertEquals("test-project", request.getProjectId());
        assertEquals("us-central1", request.getLocation());
        assertEquals("gemini-pro", request.getModel());
        assertEquals("bar", request.getRequestPayload().get("foo").asText());
    }
}
