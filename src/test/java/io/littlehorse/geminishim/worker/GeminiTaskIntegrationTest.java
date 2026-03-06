package io.littlehorse.geminishim.worker;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import io.littlehorse.sdk.common.config.LHConfig;
import io.littlehorse.sdk.worker.LHTaskWorker;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.junit.jupiter.api.Disabled;

import java.time.Duration;
import java.util.Properties;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@WireMockTest(httpPort = 8089)
@Disabled("Requires a running Docker daemon to spin up the LittleHorse standalone server")
public class GeminiTaskIntegrationTest {

  // Spin up a complete LittleHorse detached container
  @Container
  public static GenericContainer<?> lhContainer = new GenericContainer<>(
      "ghcr.io/littlehorse-enterprises/littlehorse/lh-standalone:latest")
      .withExposedPorts(2023)
      .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(2)));

  private static LHConfig config;
  private static LHTaskWorker worker;
  private static String originalApiBase;

  @BeforeAll
  public static void setup() {
    originalApiBase = GeminiTask.GEMINI_API_BASE;
    GeminiTask.GEMINI_API_BASE = "http://localhost:8089/v1beta/models/";

    // Connect the LHSDK programmatically to our Testcontainer instance
    Properties props = new Properties();
    props.put(LHConfig.API_HOST_KEY, lhContainer.getHost());
    props.put(LHConfig.API_PORT_KEY, String.valueOf(lhContainer.getMappedPort(2023)));

    config = new LHConfig(props);

    // Try registering the Workflow Specification to the container
    try {
      io.littlehorse.sdk.wfsdk.Workflow wf = io.littlehorse.sdk.wfsdk.Workflow.newWorkflow(
          GeminiWorkflow.WF_NAME,
          new GeminiWorkflow()::defineWorkflow);
      wf.registerWfSpec(config.getBlockingStub());
    } catch (Exception e) {
      throw new RuntimeException("Failed to register workflow spec against testcontainer", e);
    }

    // Initialize the worker. Will connect to testcontainer and register task defs
    worker = new LHTaskWorker(new GeminiTask(), "gemini-task-worker-test", config);
    worker.start();
  }

  @AfterAll
  public static void teardown() {
    if (worker != null) {
      worker.close();
    }
    GeminiTask.GEMINI_API_BASE = originalApiBase;
  }

  @Test
  public void testWorkerRegistersTaskDefinitionSuccessfully() throws Exception {
    // Sleep momentarily to ensure background registration has reached the server
    Thread.sleep(1000);

    // Fetch task definitions registered with LittleHorse server
    io.littlehorse.sdk.common.proto.TaskDef taskDef1 = config.getTaskDef("chat-with-gemini");
    io.littlehorse.sdk.common.proto.TaskDef taskDef2 = config.getTaskDef("generate-content");

    assertNotNull(taskDef1, "Task 'chat-with-gemini' should be registered in the LittleHorse Server");

    assertNotNull(taskDef2, "Task 'generate-content' should be registered in the LittleHorse Server");
  }

  @Test
  public void testMockWireMockIsReachableFromWorker() {
    String modelName = "gemini-2.5-flash";
    String apiKey = "integration-key";

    String mockResponse = """
        {
          "candidates": [
            {
              "content": {
                "parts": [
                  {
                    "text": "Hello User from worker locally!"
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
            .withBody(mockResponse.trim())));

    // Instead of running full WfRun request which requires knowing LH protobuf
    // layout
    // to submit a run programmatic, we can execute the task method independently.
    GeminiTask localTaskToTestRoute = new GeminiTask();
    String result = localTaskToTestRoute.chatWithGemini("Hello from integration", apiKey, modelName);

    assertEquals("Hello User from worker locally!", result);
  }
}
