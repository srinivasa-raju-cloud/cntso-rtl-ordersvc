package com.contoso.retail.ordersvc.model.entity;

/**
 * Represents the lifecycle states of a Contoso retail order.
 *
 * <p>Valid transitions:
 * PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
 *                                              → CANCELLED
 *                        → CANCELLED
 *         → CANCELLED
 */
public enum RtlOrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED;

    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED || this == PROCESSING;
    }

    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED || this == REFUNDED;
    }
}
