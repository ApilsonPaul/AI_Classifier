package com.SBP.Ticket_Service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SBP.Ticket_Service.client.ClassifierClient;
import com.SBP.Ticket_Service.client.TicketClassification;
import com.SBP.Ticket_Service.dto.CreateTicketRequest;
import com.SBP.Ticket_Service.dto.TicketResponse;
import com.SBP.Ticket_Service.entity.Ticket;
import com.SBP.Ticket_Service.entity.TicketStatus;
import com.SBP.Ticket_Service.repository.TicketRepository;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private final TicketRepository ticketRepository;
    private final ClassifierClient classifierClient;

    public TicketService(TicketRepository ticketRepository, ClassifierClient classifierClient) {
        this.ticketRepository = ticketRepository;
        this.classifierClient = classifierClient;
    }

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        log.info("Creating ticket for requester='{}', subject='{}'", request.requesterEmail(), request.subject());

        TicketClassification classification = classifierClient.classify(request.subject(), request.description());
        log.info("Classification result for ticket: intent={}, priority={}, team={}",
                classification.intent(), classification.priority(), classification.suggestedTeam());

        Ticket ticket = new Ticket();
        ticket.setSubject(request.subject());
        ticket.setDescription(request.description());
        ticket.setRequesterEmail(request.requesterEmail());
        ticket.setStatus(TicketStatus.OPEN);

        ticket.setIntent(classification.intent());
        ticket.setSentiment(classification.sentiment());
        ticket.setPriority(classification.priority());
        ticket.setSuggestedTeam(classification.suggestedTeam());

        Ticket saved = ticketRepository.save(ticket);
        log.info("Ticket created successfully with id={}", saved.getId());
        return TicketResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public TicketResponse getById(Long id) throws Exception {
        log.debug("Fetching ticket by id={}", id);
        return TicketResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> list(Pageable pagable) {
        log.debug("Listing tickets pageable: page={}, size={}", pagable.getPageNumber(), pagable.getPageSize());
        return ticketRepository.findAll(pagable).map(TicketResponse::from);
    }

    @Transactional
    public TicketResponse updateStatus(Long id, TicketStatus status) throws Exception {
        log.info("Updating ticket id={} status to {}", id, status);
        Ticket ticket = findOrThrow(id);
        ticket.setStatus(status);
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    @Transactional
    public void delete(Long id) throws Exception {
        log.info("Deleting ticket id={}", id);
        Ticket ticket = findOrThrow(id);
        ticketRepository.delete(ticket);
    }

    private Ticket findOrThrow(Long id) throws Exception {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new Exception("Ticket not found" + id));
    }

}
