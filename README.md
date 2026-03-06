# LittleHorse Gemini Shim

The `gemini-shim` is a Java-based [LittleHorse.io](https://littlehorse.io) Task Worker that allows you to interact with Google's Gemini models directly within your LittleHorse workflows. 

## Overview

This worker natively proxies requests to the Google GenAI REST API (specifically `generativelanguage.googleapis.com`), enabling sophisticated generative tasks within a reliable, event-driven LittleHorse process.

It registers two Task Definitions to your LittleHorse cluster:
- **`generate-content`**: The core, robust wrapper for Gemini POST requests that accepts standard JSON Trees representing Google's strict multimodal payload structures.
- **`chat-with-gemini`**: A lightweight convenience wrapper that accepts simple `String` prompt texts and returns plain `String` text content back.

## Prerequisites
- Java 17+
- Gradle (or use the included `./gradlew` wrapper)
- A running [LittleHorse server](https://littlehorse.io/docs/quickstart/)
- A [Google Gemini API Key](https://aistudio.google.com/app/apikey)

## Configuration

The `gemini-shim` integrates two different systems (LittleHorse and Google Gemini), which means it separates *Worker Configuration* from *Task Execution Configuration*.

### 1. Worker Configuration (Connecting to LittleHorse)
The worker needs to know how to connect to your LittleHorse cluster to poll for tasks. You configure this via **Environment Variables** when you start the worker:

- `LH_ADDRESS`: The gRPC host and port of the LittleHorse Server (e.g., `localhost:2023` or `my-cluster:443`).
- `LH_CLIENT_CERT` / `LH_CLIENT_KEY`: Used if your cluster uses mTLS.
- `LH_OAUTH_CLIENT_ID` / `LH_OAUTH_CLIENT_SECRET` / `LH_OAUTH_ACCESS_TOKEN_URL`: Used if your cluster requires OAuth authentication.

### 2. Task Configuration (Connecting to Google Gemini)
Unlike a rigid REST API, the worker **does not** hardcode the Gemini API key in its environment variables. 
Instead, the API Key and Model Name are passed dynamically per-request as **Workflow Variables**. This allows you to securely route different workflows through different API keys or Gemini models (like `gemini-1.5-pro` vs `gemini-2.5-flash`) on the fly!

## Usage

### Running Locally with Gradle
You can compile and start the task worker directly on your host machine:

```bash
# Configure the LittleHorse connection
export LH_ADDRESS="localhost:2023"

# Start polling for tasks
./gradlew run
```

*Upon successful start, you will see `Registered GeminiWorkflow...` and `Gemini Task Worker is now polling for tasks.` in your console output.*

### Running via Docker / Kubernetes
For production deployments, a `Dockerfile` is provided. The image uses a multi-stage build to package the JVM dependencies securely.

1. **Build the Image:**
   ```bash
   docker build -t littlehorse/gemini-shim:latest .
   ```

2. **Run as a Standalone Container:**
   ```bash
   # Use --network="host" if connecting to a local LH Server outside the container
   docker run -d \\
     -e LH_ADDRESS="localhost:2023" \\
     --network="host" \\
     littlehorse/gemini-shim:latest
   ```

3. **Deploying to Kubernetes:**
   You can easily deploy this image as a standard Kubernetes `Deployment`. Since the worker polls LittleHorse (pull-model), you do not need to expose any incoming `Service` ports! Just configure the pod environment variables to point at your LittleHorse cluster address.

### 3. Executing Tasks in a LittleHorse Workflow

To use this worker in a LittleHorse Workflow, call either `generate-content` or `chat-with-gemini` as a standard task. 

Here is an example programmatic workflow execution in Java:
```java
public void defineWorkflow(WorkflowThread wf) {
    // 1. Define workflow inputs
    WfRunVariable prompt = wf.addVariable("prompt", String.class).searchable();
    WfRunVariable apiKey = wf.addVariable("apiKey", String.class);
    WfRunVariable model = wf.addVariable("model", String.class);

    // 2. Execute the helper task 
    WfRunVariable response = wf.addVariable("response", String.class);
    response.assign(wf.execute("chat-with-gemini", prompt, apiKey, model));
}
```

When scheduling a `WfRun` request against this workflow via the `lhctl` CLI or an SDK, ensure you pass your actual Gemini API Key as an input variable.

## Testing 

This application comes with a thorough suite of unit and integration tests. 

- **Unit Tests:** Employs WireMock to safely simulate Google GenAI API endpoints offline.
- **Integration Tests:** Employs Testcontainers to dynamically spin up a `lh-standalone` instance of LittleHorse and validates the physical registration of tasks. *(Note: Requires a running Docker Daemon on your machine to execute the integration suites).*

To execute all tests and generate a local HTML coverage report:
```bash
./gradlew test jacocoTestReport
```

*Find the generated coverage report at `build/reports/jacoco/test/html/index.html`.*
