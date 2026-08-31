package com.intain.loanverify.service;

import com.intain.loanverify.model.LoanRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class AiExplanationService {
    @Value("${app.ai.api-key:}") private String apiKey;
    @Value("${app.ai.base-url:https://api.openai.com/v1}") private String baseUrl;
    @Value("${app.ai.model:gpt-4o-mini}") private String model;

    public String explain(LoanRecord l) {
        String fallback = fallback(l);
        if (apiKey == null || apiKey.isBlank()) return fallback;
        try {
            RestClient client = RestClient.builder().baseUrl(baseUrl).build();
            String prompt = "You are a financial data quality reviewer. Explain these loan data exceptions "
                    + "in simple language and suggest a safe reviewer action. Do not invent missing facts. "
                    + "Loan ID: " + l.getLoanId() + "\nIssues: " + l.getIssues()
                    + "\nValues: amount=" + l.getLoanAmount() + ", income=" + l.getAnnualIncome()
                    + ", interestRate=" + l.getInterestRate() + ", term=" + l.getLoanTermMonths();
            Map<String,Object> body = Map.of(
                    "model", model,
                    "messages", List.of(Map.of("role","user","content",prompt)),
                    "temperature", 0.1
            );
            Map<?,?> response = client.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            if (response != null && response.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                Object first = choices.get(0);
                if (first instanceof Map<?,?> m && m.get("message") instanceof Map<?,?> msg) {
                    Object content = msg.get("content");
                    if (content != null) return content.toString();
                }
            }
        } catch (Exception ignored) {}
        return fallback;
    }

    private String fallback(LoanRecord l) {
        if (l.getIssues() == null || l.getIssues().isBlank())
            return "No validation exceptions were recorded for this loan.";
        return "Reviewer explanation: " + l.getIssues()
                + ". Suggested action: verify the source document, correct only the affected fields, "
                + "then resolve the exception. The correction will be recorded in the audit trail.";
    }
}
