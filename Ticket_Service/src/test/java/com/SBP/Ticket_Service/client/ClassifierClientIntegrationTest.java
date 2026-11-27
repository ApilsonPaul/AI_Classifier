package com.SBP.Ticket_Service.client;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ClassifierClientIntegrationTest {

    @Autowired
    private ClassifierClient classifierClient;

    @Test
    void testCommunicationWithClassifier() {
        TicketClassification result = classifierClient.classify(
            "Charged twice for subscription",
            "My credit card was charged twice on November 1st for invoice #9842. Please refund the duplicate payment."
        );

        System.out.println(">>> Received Classification from AI_Classifier: " + result);
        assertNotNull(result, "Classification result should not be null");
        assertEquals("BILLING", result.intent(), "Expected BILLING intent");
        assertEquals("BILLING_TEAM", result.suggestedTeam(), "Expected BILLING_TEAM");
        assertNotEquals("UNCLASSIFIED", result.intent(), "Should not fallback to unclassified");
    }
}
