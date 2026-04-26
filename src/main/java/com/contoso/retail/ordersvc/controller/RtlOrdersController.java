package com.contoso.retail.ordersvc.controller;

import com.contoso.retail.ordersvc.model.entity.RtlOrderStatus;
import com.contoso.retail.ordersvc.model.request.CreateRtlOrderRequest;
import com.contoso.retail.ordersvc.model.request.UpdateRtlOrderStatusRequest;
import com.contoso.retail.ordersvc.model.response.RtlOrderResponse;
import com.contoso.retail.ordersvc.model.response.RtlPagedResponse;
import com.contoso.retail.ordersvc.service.IRtlOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller — Contoso Retail Order Management.
 *
 * <p>URL design:
 *   Base  : /api/v1/rtl/orders
 *   Sub   : /api/v1/rtl/orders/{orderId}
 *           /api/v1/rtl/orders/ref/{orderNumber}
 *           /api/v1/rtl/orders/{orderId}/status
 *           /api/v1/rtl/customers/{customerId}/orders/summary
 *
 * <p>Naming conventions:
 *   - Controller suffix: {@code Controller}
 *   - Handler method names: HTTP verb + resource noun
 *     e.g. postCreateOrder, getOrderById, patchOrderStatus, deleteOrder
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/rtl/orders")
@Tag(name = "rtl-orders", description = "Contoso Retail — order lifecycle management")
public class RtlOrdersController {

    private final IRtlOrderService rtlOrderService;

    @PostMapping
    @Operation(summary = "Create a new retail order")
    public ResponseEntity<RtlOrderResponse> postCreateOrder(
            @Valid @RequestBody CreateRtlOrderRequest createRequest) {

        log.info("POST /api/v1/rtl/orders — customerId={}", createRequest.getCustomerId());
        var orderResponse = rtlOrderService.createOrder(createRequest);
        var locationUri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(orderResponse.getOrderId()).toUri();
        return ResponseEntity.created(locationUri).body(orderResponse);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Fetch order by orderId (UUID)")
    public ResponseEntity<RtlOrderResponse> getOrderById(@PathVariable String orderId) {
        return rtlOrderService.fetchOrderById(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ref/{orderNumber}")
    @Operation(summary = "Fetch order by human-readable order number (CNTSO-RTL-*)")
    public ResponseEntity<RtlOrderResponse> getOrderByOrderNumber(
            @PathVariable String orderNumber) {
        return rtlOrderService.fetchOrderByOrderNumber(orderNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Search orders — filter by customerId and/or orderStatus, with pagination")
    public ResponseEntity<RtlPagedResponse<RtlOrderResponse>> getOrderSearch(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) RtlOrderStatus orderStatus,
            @RequestParam(defaultValue = "1")  @Min(1) int pageNumber,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize) {

        return ResponseEntity.ok(
                rtlOrderService.searchOrders(customerId, orderStatus, pageNumber, pageSize));
    }

    @PatchMapping("/{orderId}/status")
    @Operation(summary = "Update order status (e.g. CONFIRMED → SHIPPED)")
    public ResponseEntity<RtlOrderResponse> patchOrderStatus(
            @PathVariable String orderId,
            @Valid @RequestBody UpdateRtlOrderStatusRequest updateRequest) {

        return rtlOrderService.updateOrderStatus(orderId, updateRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "Cancel an order (only PENDING/CONFIRMED/PROCESSING allowed)")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable String orderId,
            @RequestParam(defaultValue = "Cancelled by customer") String cancellationReason) {

        boolean wasCancelled = rtlOrderService.cancelOrder(orderId, cancellationReason);
        return wasCancelled
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/customers/{customerId}/summary")
    @Operation(summary = "Fetch lifetime order summary for a customer")
    public ResponseEntity<?> getCustomerOrderSummary(@PathVariable String customerId) {
        return ResponseEntity.ok(rtlOrderService.fetchCustomerOrderSummary(customerId));
    }
}
