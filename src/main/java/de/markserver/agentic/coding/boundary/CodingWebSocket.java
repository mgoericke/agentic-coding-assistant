package de.markserver.agentic.coding.boundary;

import de.markserver.agentic.coding.control.CodingPipeline;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;


@WebSocket(path = "/coding")
public class CodingWebSocket {

    @Inject
    CodingPipeline codingPipeline;

    @Inject
    WebSocketConnection connection;

    @OnOpen
    public String onOpen() {
        return "{\"type\":\"connected\",\"content\":\"Pipeline ready.\"}";
    }

    @OnTextMessage
    @Blocking
    public void onMessage(String spec) {
        try {
            String result = codingPipeline.code(spec, connection);
            connection.sendTextAndAwait("{\"type\":\"result\",\"content\":" + toJson(result) + "}");
        } catch (Exception e) {
            connection.sendTextAndAwait("{\"type\":\"error\",\"content\":" + toJson(e.getMessage()) + "}");
        }
    }

    private String toJson(String value) {
        if (value == null) return "null";
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
}
