package com.SBP.AI_Classifier.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.SBP.AI_Classifier.dto.ClassifyRequest;
import com.SBP.AI_Classifier.dto.TicketClassification;
import com.SBP.AI_Classifier.service.TicketClassifierService;

@RestController 
@RequestMapping("/api/classify")
@Tag(name = "Classification", description = "AI Support Ticket Classification API")
public class ClassifierController {

    private static final Logger log = LoggerFactory.getLogger(ClassifierController.class);

    private final TicketClassifierService ticketClassifierService;

    public ClassifierController(TicketClassifierService ticketClassifierService){
        this.ticketClassifierService = ticketClassifierService;
    }

    @PostMapping({"", "/"})
    @Operation(summary = "Classify support ticket", description = "Analyzes ticket subject and description using LLM to return intent, sentiment, priority, and suggested team.")
    @ApiResponse(responseCode = "200", description = "Ticket classified successfully")
    @ApiResponse(responseCode = "400", description = "Validation error on subject or description")
    @ApiResponse(responseCode = "503", description = "AI Provider unavailable")
    public ResponseEntity<TicketClassification> classify(
        @RequestBody @Valid ClassifyRequest request
    ){
        log.info("POST /api/classify received for subject='{}'", request.subject());
        TicketClassification response = ticketClassifierService.classify(request);
        log.info("Classification successfully returned: intent={}, priority={}, team={}",
                response.intent(), response.priority(), response.suggestedTeam());
        return ResponseEntity.ok(response);
    }

}
