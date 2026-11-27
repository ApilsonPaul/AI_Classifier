package com.SBP.Ticket_Service.dto;

import com.SBP.Ticket_Service.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(

        @NotNull(message = "Status must not be null") TicketStatus status) {
}
