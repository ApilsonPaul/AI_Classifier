package com.SBP.Ticket_Service.dto;

import com.SBP.Ticket_Service.entity.Ticket;
import com.SBP.Ticket_Service.entity.TicketStatus;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String subject,
        String description,
        String requesterEmail,
        TicketStatus status,
        String priority,
        String sentiment,
        String intent,
        String suggestedTeam,
        Instant createdAt,
        Instant updatedAt) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.getId(),
                ticket.getSubject(), ticket.getDescription(), ticket.getRequesterEmail(),
                ticket.getStatus(), ticket.getPriority(), ticket.getSentiment(),
                ticket.getIntent(), ticket.getSuggestedTeam(), ticket.getCreatedAt(), ticket.getUpdatedAt());
    }
}
