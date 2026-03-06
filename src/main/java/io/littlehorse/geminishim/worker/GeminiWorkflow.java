package io.littlehorse.geminishim.worker;

import io.littlehorse.sdk.wfsdk.WfRunVariable;
import io.littlehorse.sdk.wfsdk.WorkflowThread;

public class GeminiWorkflow {
    public static final String WF_NAME = "gemini-chat";

    public void defineWorkflow(WorkflowThread wf) {
        // Define input variables for the workflow
        WfRunVariable prompt = wf.addVariable("prompt", String.class).searchable();
        WfRunVariable apiKey = wf.addVariable("apiKey", String.class);
        WfRunVariable model = wf.addVariable("model", String.class);

        // Define a variable to hold the output response
        WfRunVariable response = wf.addVariable("response", String.class);

        // Execute the helper task, passing in the workflow variables
        // Assign the output of the task to the 'response' variable
        response.assign(wf.execute("chat-with-gemini", prompt, apiKey, model));
    }
}
