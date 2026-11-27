package com.SBP.AI_Classifier.exception;

import java.time.Instant;

public record ApiError(
        Instant timeStamp,
        int status,
        String message,
        String path) {
}
