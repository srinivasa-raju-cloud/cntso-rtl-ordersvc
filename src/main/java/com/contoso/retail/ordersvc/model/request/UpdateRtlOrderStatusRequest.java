package com.contoso.retail.ordersvc.model.request;

import com.contoso.retail.ordersvc.model.entity.RtlOrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRtlOrderStatusRequest {

    @NotNull(message = "orderStatus is required")
    private RtlOrderStatus orderStatus;

    private String statusChangeReason;
}
