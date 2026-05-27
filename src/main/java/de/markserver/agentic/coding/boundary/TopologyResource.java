package de.markserver.agentic.coding.boundary;

import de.markserver.agentic.coding.control.CodingPipeline;
import dev.langchain4j.agentic.observability.HtmlReportGenerator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@ApplicationScoped
@Path("/topology")
@Produces(MediaType.TEXT_HTML)
public class TopologyResource {
    final CodingPipeline codingPipeline;

    @Inject
    public TopologyResource(CodingPipeline codingPipeline) {
        this.codingPipeline = codingPipeline;
    }

    @GET
    public String topology() {
        return HtmlReportGenerator.generateReport(codingPipeline.agentMonitor());
    }
}
