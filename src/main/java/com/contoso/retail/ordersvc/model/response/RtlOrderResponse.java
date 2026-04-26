package com.contoso.retail.ordersvc.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Outbound response DTO for a Contoso Retail order.
 * Suffix: {@code Response} on all outbound DTOs.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RtlOrderResponse {
    private String orderId;
    private String orderNumber;
    private String customerId;
    private String customerEmail;
    private String customerName;
    private String orderStatus;
    private List<RtlOrderLineItemResponse> lineItems;
    private RtlShippingAddressResponse shippingAddress;
    private BigDecimal subTotal;
    private BigDecimal taxAmount;
    private BigDecimal shippingCharge;
    private BigDecimal orderTotal;
    private String currencyCode;
    private String paymentMethod;
    private String orderNotes;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant shippedAt;
    private Instant deliveredAt;
}
