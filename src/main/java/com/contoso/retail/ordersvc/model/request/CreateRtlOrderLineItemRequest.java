package com.contoso.retail.ordersvc.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateRtlOrderLineItemRequest {

    @NotBlank(message = "productId is required")
    private String productId;

    @NotBlank(message = "productSku is required")
    private String productSku;

    @NotBlank
    @Size(max = 200)
    private String productName;

    @Min(value = 1, message = "orderedQty must be at least 1")
    @Max(value = 999)
    private int orderedQty;

    @NotNull
    @DecimalMin(value = "0.01", message = "unitSellingPrice must be greater than zero")
    private BigDecimal unitSellingPrice;

    @DecimalMin(value = "0.00")
    private BigDecimal lineDiscountAmount = BigDecimal.ZERO;
}
