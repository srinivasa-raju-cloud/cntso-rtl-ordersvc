package com.contoso.retail.ordersvc.service;

import com.contoso.retail.ordersvc.model.entity.RtlOrderStatus;
import com.contoso.retail.ordersvc.model.request.CreateRtlOrderRequest;
import com.contoso.retail.ordersvc.model.request.UpdateRtlOrderStatusRequest;
import com.contoso.retail.ordersvc.model.response.RtlOrderResponse;
import com.contoso.retail.ordersvc.model.response.RtlPagedResponse;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service contract for Contoso Retail order operations.
 *
 * <p>Naming conventions applied:
 *   - Interface prefix: {@code I} (IRtlOrderService)
 *   - Domain prefix:    {@code Rtl} on all retail types
 *   - Method names:     verb + noun, camelCase
 *                       e.g. createOrder, fetchOrderById, searchOrders
 */
public interface IRtlOrderService {

    RtlOrderResponse createOrder(CreateRtlOrderRequest createRequest);

    Optional<RtlOrderResponse> fetchOrderById(String orderId);

    Optional<RtlOrderResponse> fetchOrderByOrderNumber(String orderNumber);

    RtlPagedResponse<RtlOrderResponse> searchOrders(
            String customerId,
            RtlOrderStatus orderStatus,
            int pageNumber,
            int pageSize);

    Optional<RtlOrderResponse> updateOrderStatus(String orderId, UpdateRtlOrderStatusRequest updateRequest);

    boolean cancelOrder(String orderId, String cancellationReason);

    RtlCustomerOrderSummary fetchCustomerOrderSummary(String customerId);

    /** Summary aggregate for a customer's order history. */
    record RtlCustomerOrderSummary(
            String customerId,
            int totalOrderCount,
            int activeOrderCount,
            int completedOrderCount,
            int cancelledOrderCount,
            BigDecimal lifetimeOrderValue
    ) {}
}
