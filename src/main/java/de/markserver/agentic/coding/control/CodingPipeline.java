package de.markserver.agentic.coding.control;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.agentic.observability.AgentMonitor;
import dev.langchain4j.agentic.scope.ResultWithAgenticScope;
import dev.langchain4j.model.chat.ChatModel;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

@ApplicationScoped
public class CodingPipeline {

    final ChatModel chatModel;
    final AgentMonitor agentMonitor;

    public CodingPipeline(ChatModel chatModel) {
        this.chatModel = chatModel;
        this.agentMonitor = new AgentMonitor();
    }

    public String code(String spec, WebSocketConnection connection) {
        WebSocketAgentListener listener = new WebSocketAgentListener(connection);

        CodingAgents.Coder coder = AgenticServices.agentBuilder(CodingAgents.Coder.class)
                .chatModel(chatModel)
                .listener(listener)
                .build();

        CodingAgents.Reviewer reviewer = AgenticServices.agentBuilder(CodingAgents.Reviewer.class)
                .chatModel(chatModel)
                .listener(listener)
                .build();

        CodingAgents.Editor editor = AgenticServices.agentBuilder(CodingAgents.Editor.class)
                .chatModel(chatModel)
                .listener(listener)
                .build();

        CodingAgents.SecurityReviewer securityReviewer = AgenticServices.agentBuilder(CodingAgents.SecurityReviewer.class)
                .chatModel(chatModel)
                .listener(listener)
                .build();

        CodingAgents.SecurityEditor securityEditor = AgenticServices.agentBuilder(CodingAgents.SecurityEditor.class)
                .chatModel(chatModel)
                .listener(listener)
                .build();

        // Code Quality: reviews the code from the coder
        // approves the code or triggers the editor to write the code again
        UntypedAgent codeReviewLoop = AgenticServices.loopBuilder()
                .subAgents(reviewer, editor)
                .outputKey("review_status")
                .exitCondition(scope -> scope.readState("review_status").toString()
                        .trim().contains("APPROVED"))
                .maxIterations(3)
                .build();

        // security Review
        UntypedAgent securityReviewLoop = AgenticServices.loopBuilder()
                .subAgents(securityEditor, securityReviewer)
                .outputKey("security_status")
                .exitCondition(scope -> scope.readState("security_status").toString()
                        .trim().contains("APPROVED"))
                .build();

        // Writes initial code and hands it over to codingRouter
        UntypedAgent codingAssistant = AgenticServices.sequenceBuilder()
                .listener(agentMonitor)
                .subAgents(coder, reviewer, codeReviewLoop, securityReviewer, securityReviewLoop)
                .outputKey("code")
                .build();

        ResultWithAgenticScope<String> result = codingAssistant.invokeWithAgenticScope(
                Map.of("spec", spec)
        );

        return result.result();
    }

    public AgentMonitor agentMonitor() {
        return agentMonitor;
    }

}
