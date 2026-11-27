package com.SBP.Ticket_Service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.SBP.Ticket_Service.dto.CreateTicketRequest;
import com.SBP.Ticket_Service.dto.TicketResponse;
import com.SBP.Ticket_Service.dto.UpdateTicketStatusRequest;
import com.SBP.Ticket_Service.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private static final Logger log = LoggerFactory.getLogger(TicketController.class);

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@RequestBody @Valid CreateTicketRequest request) {
        log.info("POST /api/tickets received: requester='{}', subject='{}'", request.requesterEmail(), request.subject());
        TicketResponse response = ticketService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getById(@PathVariable Long id) throws Exception {
        log.debug("GET /api/tickets/{}", id);
        TicketResponse response = ticketService.getById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public Page<TicketResponse> list(Pageable pageable) {
        log.debug("GET /api/tickets (page={}, size={})", pageable.getPageNumber(), pageable.getPageSize());
        return ticketService.list(pageable);
    }

    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(
            @PathVariable Long id, @RequestBody @Valid UpdateTicketStatusRequest request) throws Exception {
        log.info("PATCH /api/tickets/{}/status -> {}", id, request.status());
        return ticketService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws Exception {
        log.info("DELETE /api/tickets/{}", id);
        ticketService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
