package io.littlehorse.geminishim.worker;

import io.littlehorse.sdk.common.config.LHConfig;
import io.littlehorse.sdk.worker.LHTaskWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GeminiWorkerMain {
    private static final Logger log = LoggerFactory.getLogger(GeminiWorkerMain.class);

    public static void main(String[] args) {
        log.info("Starting Gemini Task Worker...");

        // LHConfig will automatically pick up configuration from environment variables
        // such as LH_ADDRESS, etc.
        LHConfig config = new LHConfig();

        // 1. Register the Workflow Specification
        try {
            io.littlehorse.sdk.wfsdk.Workflow wf = io.littlehorse.sdk.wfsdk.Workflow.newWorkflow(
                    GeminiWorkflow.WF_NAME,
                    new GeminiWorkflow()::defineWorkflow);
            wf.registerWfSpec(config.getBlockingStub());
            log.info("Registered GeminiWorkflow with LittleHorse server!");
        } catch (Exception e) {
            log.warn("Could not register Workflow (is LittleHorse running?): {}", e.getMessage());
        }

        // 2. Initialize the worker with our task method
        LHTaskWorker worker = new LHTaskWorker(new GeminiTask(), "gemini-task-worker", config);

        // 3. Register shutting down hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down Gemini Task Worker...");
            worker.close();
        }));

        // Start polling for tasks
        worker.start();
        log.info("Gemini Task Worker is now polling for tasks.");
    }
}
