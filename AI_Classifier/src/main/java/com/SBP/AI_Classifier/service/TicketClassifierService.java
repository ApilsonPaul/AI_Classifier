
package com.SBP.AI_Classifier.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import com.SBP.AI_Classifier.dto.ClassifyRequest;
import com.SBP.AI_Classifier.dto.TicketClassification;
import com.SBP.AI_Classifier.exception.AiProviderException;

import io.github.resilience4j.retry.annotation.Retry;

@Service
public class TicketClassifierService {

   private static final Logger log = LoggerFactory.getLogger(TicketClassifierService.class);

   private final ChatClient chatClient;

   public TicketClassifierService(ChatClient.Builder chatClientBuilder) {
      this.chatClient = chatClientBuilder.build();
   }

   private static final PromptTemplate CLASSIFY_TEMPLATE = new PromptTemplate(
         """
               You are an expert customer support ticket classification assistant for a SaaS company.
               Analyze the customer support ticket carefully based on its actual content, context, and meaning.

               CLASSIFICATION RULES:

               1. Analyze the actual meaning of the subject and description.
                  Do not classify based solely on isolated keywords.

               2. INTENT:
                  - BILLING: Invoices, payments, refunds, subscription charges, renewal, or pricing disputes.
                  - TECHNICAL_ISSUE: Bugs, application errors, crashes, performance problems, API failures, or integration issues.
                  - ACCOUNT_ACCESS: Login issues, MFA/2FA problems, password resets, account lockouts, or authentication issues.
                  - FEATURE_REQUEST: Requests for new features, enhancements, or improvements to existing functionality.
                  - GENERAL_QUERY: General inquiries, how-to questions, documentation, or requests that do not fit the above categories.

               3. SENTIMENT:
                  - POSITIVE: Praise, appreciation, gratitude, or satisfied tone.
                  - NEUTRAL: Objective, matter-of-fact tone without strong emotional indicators.
                  - NEGATIVE: Frustration, anger, dissatisfaction, distress, disappointment, or hostility.
                  - Do not automatically assign NEUTRAL to unusual, distressed, or angry messages.

               4. PRIORITY:
                  - LOW: General questions, minor inquiries, how-to requests, or non-urgent feedback.
                  - MEDIUM: Normal issues affecting an individual user with available workarounds.
                  - HIGH: Major functionality outage, billing disputes, data discrepancies, or multiple users affected.
                  - URGENT: Complete system outage, data breaches, security incidents, imminent danger, credible threats of violence, or emergencies requiring immediate human intervention.

               5. TEAM ROUTING:
                  - BILLING issues -> BILLING_TEAM
                  - TECHNICAL_ISSUE -> TECHNICAL_SUPPORT
                  - ACCOUNT_ACCESS -> ACCOUNT_MANAGEMENT
                  - FEATURE_REQUEST -> CUSTOMER_SUPPORT
                  - GENERAL_QUERY -> CUSTOMER_SUPPORT

               6. SAFETY & THREAT POLICY:
                  If a ticket contains a credible threat of violence, an indication of an attempted violent act,
                  imminent danger, self-harm, or an emergency:
                  - Do not classify it as an ordinary low-priority general query.
                  - Assign URGENT priority.
                  - Assign NEGATIVE sentiment.
                  - Route to CUSTOMER_SUPPORT for immediate human supervisor escalation.
                  - Do not ignore the threat simply because it is unrelated to software.

               7. MULTIPLE ISSUES:
                  Identify the primary intent based on the most critical issue affecting the customer.
                  Consider the overall severity and urgency of all mentioned issues when determining priority.

               8. Do not invent information that is not present in the ticket.

               CUSTOMER SUPPORT TICKET:
               Subject: {subject}
               Description: {description}
               """);

   @Retry(name = "groq-classify")
   public TicketClassification classify(ClassifyRequest request) {
      log.info("Classifying ticket with Groq LLM [subject='{}']", request.subject());
      long startTime = System.currentTimeMillis();

      Prompt prompt = CLASSIFY_TEMPLATE.create(Map.of(
            "subject", request.subject(),
            "description", request.description()));
      try {
         TicketClassification result = chatClient.prompt(prompt)
               .call().entity(TicketClassification.class);

         if (result == null) {
            log.warn("Groq returned empty response for subject='{}'", request.subject());
            throw new AiProviderException("Groq returned and empty classification");
         }
         long duration = System.currentTimeMillis() - startTime;
         log.info("Groq classification completed in {} ms: intent={}, sentiment={}, priority={}, suggestedTeam={}",
               duration, result.intent(), result.sentiment(), result.priority(), result.suggestedTeam());
         return result;
      } catch (AiProviderException ex) {
         log.error("Groq provider error after {} ms: {}", System.currentTimeMillis() - startTime, ex.getMessage());
         throw ex;
      } catch (Exception ex) {
         log.error("Groq call failed after {} ms: {}", System.currentTimeMillis() - startTime, ex.getMessage());
         throw new AiProviderException("Groq failed: " + ex.getMessage());
      }
   }
}
