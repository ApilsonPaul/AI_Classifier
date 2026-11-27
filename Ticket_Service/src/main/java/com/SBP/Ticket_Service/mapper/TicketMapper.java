package com.SBP.Ticket_Service.mapper;

import com.SBP.Ticket_Service.entity.Ticket;
import com.SBP.Ticket_Service.dto.TicketResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    TicketResponse toResponse(Ticket ticket);
}
