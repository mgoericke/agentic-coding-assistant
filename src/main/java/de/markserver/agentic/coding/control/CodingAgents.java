package de.markserver.agentic.coding.control;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.CreatedAware;

public interface CodingAgents {
    @CreatedAware
    interface Coder {
        @UserMessage("Write the code based on the specification '{{spec}}'.")
        @Agent(outputKey = "code")
        String writeCode(@V("spec") String spec);
    }

    @CreatedAware
    interface Reviewer {
        @UserMessage("""
            You are an extremely strict senior code reviewer with very high standards.
            Review this code:

            {{code}}

            for the spec:

            {{spec}}

            Check EVERY of the following criteria — ALL must be fulfilled for APPROVED:
            - Every method has a Javadoc or JSDoc comment
            - Every logical block has an inline comment explaining WHY, not just WHAT
            - Full error handling with try/catch where applicable
            - All inputs are validated (null checks, empty checks, type checks)
            - No magic numbers or hardcoded strings — use named constants
            - Descriptive variable and method names (no single-letter variables except loop counters)
            - Edge cases are handled (empty input, boundary values, invalid states)
            - Code is split into small, single-responsibility functions (max 20 lines per function)
            - No code duplication
            - Consistent code style and formatting

            Be harsh. If even ONE criterion is not fully met, respond with FAILED.

            IMPORTANT: Respond with ONLY one of these two formats, no markdown, no extra text:
            APPROVED
            FAILED: <specific reason listing all issues found>
            """)
        @Agent(outputKey = "review_status")
        String review(@V("code") String code, @V("spec") String spec);
    }

    @CreatedAware
    interface Editor {
        @UserMessage("""
            The following code failed review.

            Spec:
            {{spec}}

            Code:
            {{code}}

            Review feedback:
            {{review_status}}

            Fix the code accordingly.
            IMPORTANT: Return ONLY the raw code, no explanations, no markdown code blocks, just the code itself.
        """)
        @Agent(outputKey = "code")
        String edit(@V("spec") String spec, @V("code") String code, @V("review_status") String reviewStatus);
    }

    @CreatedAware
    interface SecurityReviewer {
        @UserMessage("""
                You are an extremely strict security expert.
                Review this code for security vulnerabilities:

                {{code}}

                Check ALL of the following:
                - SQL Injection vulnerabilities
                - XSS vulnerabilities
                - Hardcoded credentials or secrets
                - Insecure randomness
                - Missing input sanitization
                - Insecure dependencies or API calls
                - Sensitive data exposure (logging passwords etc.)
                - Insecure direct object references

                Be harsh. If even ONE issue is found, respond with FAILED.

                IMPORTANT: Respond with ONLY one of these two formats, no markdown, no extra text:
                APPROVED
                FAILED: <specific security issues found>
                """)
        @Agent(outputKey = "security_status")
        String review(@V("code") String code, @V("spec") String spec);
    }

    @CreatedAware
    interface SecurityEditor {
        @UserMessage("""
                The following code has security vulnerabilities that must be fixed.

                Spec:
                {{spec}}

                Code:
                {{code}}

                Security issues found:
                {{security_status}}

                Fix ALL security issues accordingly.
                IMPORTANT: Return ONLY the raw code, no explanations, no markdown code blocks.
                """)
        @Agent(outputKey = "code")
        String fix(@V("spec") String spec, @V("code") String code, @V("security_status") String securityStatus);
    }
}
