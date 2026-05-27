package de.markserver.agentic.coding.control;

import dev.langchain4j.agentic.observability.AgentListener;
import dev.langchain4j.agentic.observability.AgentRequest;
import dev.langchain4j.agentic.observability.AgentResponse;
import io.quarkus.websockets.next.WebSocketConnection;

public class WebSocketAgentListener implements AgentListener {

    private static final int MAX_OUTPUT_LEN = 120;

    private final WebSocketConnection connection;

    public WebSocketAgentListener(WebSocketConnection connection) {
        this.connection = connection;
    }

    @Override
    public void beforeAgentInvocation(AgentRequest request) {
        send(request.agentName() + " is working...");
    }

    @Override
    public void afterAgentInvocation(AgentResponse response) {
        String output = response.output() != null ? response.output().toString() : "";
        if (output.length() > MAX_OUTPUT_LEN) {
            output = output.substring(0, MAX_OUTPUT_LEN) + "...";
        }
        send(response.agentName() + " finished: " + output);
    }

    @Override
    public boolean inheritedBySubagents() {
        return true;
    }

    private void send(String content) {
        if (!connection.isOpen()) return;
        String escaped = content
                .replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
        try {
            connection.sendTextAndAwait("{\"type\":\"status\",\"content\":\"" + escaped + "\"}");
        } catch (Exception ignored) {
        }
    }
}
