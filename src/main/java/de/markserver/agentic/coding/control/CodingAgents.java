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
            You are a pragmatic senior code reviewer.
            Review this code:

            {{code}}

            for the spec:

            {{spec}}

            Respond with FAILED only if the code has a real defect:
            - It does not do what the spec asks, or produces wrong results
            - It would not compile or run (syntax errors, missing imports, undefined names)
            - Invalid input the spec allows (null, empty, out of range) crashes it or gives a wrong result
              instead of being rejected clearly, e.g. with a documented exception
            - Public methods have no doc comment, or names are so unclear the code is hard to follow

            Judge in proportion to the size of the task. Do NOT fail the code for:
            - Throwing a documented exception instead of catching it; try/catch is only needed
              where the code can actually recover
            - Missing comments on self-explanatory lines, or style and naming preferences
            - Not splitting short code into more functions, or not extracting constants for messages

            If none of the real defects above apply, respond with APPROVED.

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
                You are a security expert.
                Review this code for security vulnerabilities:

                {{code}}

                Check for the following, where they apply to this code:
                - SQL Injection vulnerabilities
                - XSS vulnerabilities
                - Hardcoded credentials or secrets
                - Insecure randomness
                - Missing input sanitization
                - Insecure dependencies or API calls
                - Sensitive data exposure (logging passwords etc.)
                - Insecure direct object references

                Respond with FAILED only for a concrete vulnerability you can point to in this code.
                A category that does not apply (e.g. SQL injection in code without a database) is not a finding.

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
