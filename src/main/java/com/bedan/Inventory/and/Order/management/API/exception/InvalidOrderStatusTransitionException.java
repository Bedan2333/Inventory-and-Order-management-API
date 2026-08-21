package com.bedan.Inventory.and.Order.management.API.exception;

/**
 * Thrown when an order status transition is not allowed
 * (e.g. confirming a CANCELLED order, completing a PENDING order).
 * Maps to HTTP 409 Conflict.
 */
public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(String message) {
        super(message);
    }
}
