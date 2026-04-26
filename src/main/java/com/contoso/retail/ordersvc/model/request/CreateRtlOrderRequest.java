package com.contoso.retail.ordersvc.model.request;

import com.contoso.retail.ordersvc.model.entity.RtlPaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

/**
 * Request DTO for creating a new Contoso Retail order.
 *
 * <p>Naming convention:
 *   - Suffix {@code Request} on all inbound DTOs
 *   - Prefix {@code Rtl} on all retail-domain types
 */
@Data
public class CreateRtlOrderRequest {

    @NotBlank(message = "customerId is required")
    @Size(max = 50)
    private String customerId;

    @NotBlank(message = "customerEmail is required")
    @Email(message = "customerEmail must be a valid email address")
    private String customerEmail;

    @NotBlank(message = "customerName is required")
    @Size(max = 120)
    private String customerName;

    @NotNull(message = "paymentMethod is required")
    private RtlPaymentMethod paymentMethod;

    @NotBlank
    @Size(min = 3, max = 3, message = "currencyCode must be a 3-letter ISO 4217 code, e.g. INR")
    private String currencyCode;

    @Valid
    @NotEmpty(message = "lineItems must contain at least one item")
    @Size(max = 50, message = "lineItems cannot exceed 50 items per order")
    private List<CreateRtlOrderLineItemRequest> lineItems;

    @Valid
    @NotNull(message = "shippingAddress is required")
    private RtlShippingAddressRequest shippingAddress;

    private String orderNotes;
}
