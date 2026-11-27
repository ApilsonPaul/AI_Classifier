package com.SBP.Ticket_Service.client;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Component
public class ClassifierClient {
    private final WebClient classifierWebClient;
    private final Duration callTimeout;

    private static final Logger log = LoggerFactory.getLogger(ClassifierClient.class);

    public ClassifierClient(
            WebClient classifierWebClient,
            @Value("${app.classifier-service.timeout-ms:4000}") long timeoutMs) {
        this.classifierWebClient = classifierWebClient;
        this.callTimeout = Duration.ofMillis(timeoutMs);
    }

    @CircuitBreaker(name = "classifier", fallbackMethod = "classifyFallBack")
    @Retry(name = "classifier", fallbackMethod = "classifyFallBack")
    public TicketClassification classify(String subject, String description) {
        log.info("Calling AI Classifier service for subject='{}'", subject);
        long startTime = System.currentTimeMillis();

        TicketClassification response = classifierWebClient.post()
                .uri("/api/classify")
                .bodyValue(new ClassifyRequest(subject, description))
                .retrieve()
                .bodyToMono(TicketClassification.class)
                .block(callTimeout);

        long duration = System.currentTimeMillis() - startTime;
        log.info("Received AI classification in {} ms: intent={}, priority={}, team={}",
                duration,
                response != null ? response.intent() : "null",
                response != null ? response.priority() : "null",
                response != null ? response.suggestedTeam() : "null");

        return response;
    }

    @SuppressWarnings("unused")
    private TicketClassification classifyFallBack(String subject, String description,
            Throwable throwable) {
        log.warn("AI classifier service is unavailable or failed after retries. Reason: '{}'. Falling back to default UNCLASSIFIED.",
                throwable.getMessage() != null ? throwable.getMessage() : throwable.toString());

        return TicketClassification.unclassified();
    }

}
