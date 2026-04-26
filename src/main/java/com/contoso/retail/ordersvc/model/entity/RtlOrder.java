package com.contoso.retail.ordersvc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Core domain entity — Contoso Retail Order.
 *
 * <p>Naming convention: prefix {@code Rtl} (Retail) on all domain types
 * to avoid ambiguity when multiple bounded contexts share the classpath.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RtlOrder {

    /** Surrogate key — UUID v4, generated on creation. */
    @Builder.Default
    private String orderId = UUID.randomUUID().toString();

    /**
     * Human-readable order reference.
     * Format: CNTSO-RTL-{YYYYMMDD}-{5-digit-seq}
     * Example: CNTSO-RTL-20240125-84321
     */
    private String orderNumber;

    private String customerId;
    private String customerEmail;
    private String customerName;

    @Builder.Default
    private RtlOrderStatus orderStatus = RtlOrderStatus.PENDING;

    @Builder.Default
    private List<RtlOrderLineItem> lineItems = new ArrayList<>();

    private RtlShippingAddress shippingAddress;

    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal shippingCharge = BigDecimal.ZERO;

    /** ISO 4217 currency code, e.g. INR, USD. */
    private String currencyCode;

    private RtlPaymentMethod paymentMethod;
    private String orderNotes;

    /* ── Audit fields ──────────────────────────────── */
    @Builder.Default private Instant createdAt  = Instant.now();
    @Builder.Default private Instant updatedAt  = Instant.now();
    private Instant shippedAt;
    private Instant deliveredAt;
    private String  createdByUserId;
    @Builder.Default private String updatedByUserId = "system";

    /* ── Computed properties ───────────────────────── */
    public BigDecimal getSubTotal() {
        return lineItems.stream()
                .map(RtlOrderLineItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getOrderTotal() {
        return getSubTotal().add(taxAmount).add(shippingCharge);
    }
}
