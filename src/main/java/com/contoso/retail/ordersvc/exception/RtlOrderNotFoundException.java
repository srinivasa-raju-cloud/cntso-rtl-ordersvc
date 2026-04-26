package com.contoso.retail.ordersvc.exception;

/**
 * Thrown when a requested retail order does not exist in the store.
 * Naming: domain prefix Rtl + entity name + exception type.
 */
public class RtlOrderNotFoundException extends RuntimeException {
    public RtlOrderNotFoundException(String orderId) {
        super("Retail order not found: orderId=" + orderId);
    }
}
