package com.SBP.Ticket_Service.exception;

import java.time.Instant;

public record ApiError(
        Instant timeStamp,
        int status,
        String message,
        String path) {
}