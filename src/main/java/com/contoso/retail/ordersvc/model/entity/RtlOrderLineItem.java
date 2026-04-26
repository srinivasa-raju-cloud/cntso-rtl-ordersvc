package com.contoso.retail.ordersvc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RtlOrderLineItem {

    @Builder.Default
    private String lineItemId = UUID.randomUUID().toString();

    /** Internal product identifier. */
    private String productId;

    /**
     * Stock-keeping unit — format: RTL-{CATEGORY}-{COLOR}-{SIZE}
     * Example: RTL-SHOE-BLK-42
     */
    private String productSku;

    private String productName;

    private int orderedQty;

    private BigDecimal unitSellingPrice;

    @Builder.Default
    private BigDecimal lineDiscountAmount = BigDecimal.ZERO;

    public BigDecimal getLineTotal() {
        return unitSellingPrice
                .multiply(BigDecimal.valueOf(orderedQty))
                .subtract(lineDiscountAmount);
    }
}
