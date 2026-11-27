package com.SBP.Ticket_Service.repository;

import com.SBP.Ticket_Service.entity.Ticket;
import com.SBP.Ticket_Service.entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDateTime;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByUpdatedAt(LocalDateTime updatedAt);
}
