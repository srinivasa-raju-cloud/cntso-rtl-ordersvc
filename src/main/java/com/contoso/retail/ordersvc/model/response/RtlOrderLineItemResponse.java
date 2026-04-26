package com.contoso.retail.ordersvc.model.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class RtlOrderLineItemResponse {
    private String lineItemId;
    private String productId;
    private String productSku;
    private String productName;
    private int orderedQty;
    private BigDecimal unitSellingPrice;
    private BigDecimal lineDiscountAmount;
    private BigDecimal lineTotal;
}
