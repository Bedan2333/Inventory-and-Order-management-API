package com.bedan.Inventory.and.Order.management.API.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Consistent error response body returned for all API errors.
 *
 * Example:
 * {
 *   "timestamp": "2026-07-31T14:00:00",
 *   "status": 409,
 *   "error": "Conflict",
 *   "message": "Insufficient stock for product KEYBOARD-001",
 *   "path": "/api/orders"
 * }
 */
@Data
@Builder
public class ErrorResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    private int status;
    private String error;
    private String message;
    private String path;
}
