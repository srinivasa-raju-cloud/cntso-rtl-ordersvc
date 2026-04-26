package com.contoso.retail.ordersvc.service;

import com.contoso.retail.ordersvc.model.entity.*;
import com.contoso.retail.ordersvc.model.request.CreateRtlOrderRequest;
import com.contoso.retail.ordersvc.model.request.UpdateRtlOrderStatusRequest;
import com.contoso.retail.ordersvc.model.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * In-memory implementation of {@link IRtlOrderService}.
 *
 * <p>Uses a thread-safe {@link ConcurrentHashMap} — no DB required.
 * In production, replace with a {@code RtlOrderRepositoryImpl} backed by
 * Azure Cosmos DB or PostgreSQL following the Repository pattern.
 *
 * <p>Naming conventions applied here:
 *   - Class suffix: {@code Impl} for concrete service implementations
 *   - Private fields: camelCase, no Hungarian notation
 *   - Constants: UPPER_SNAKE_CASE
 *   - Helper methods: private, prefixed with verb (mapTo*, buildOrder*, calc*)
 */
@Slf4j
@Service
public class RtlOrderServiceImpl implements IRtlOrderService {

    private static final BigDecimal TAX_RATE_PERCENTAGE      = new BigDecimal("0.08");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD   = new BigDecimal("1000.00");
    private static final BigDecimal STANDARD_SHIPPING_CHARGE  = new BigDecimal("99.00");
    private static final String     ORDER_NUMBER_PREFIX        = "CNTSO-RTL";

    /** Thread-safe in-memory backing store. Key = orderId (UUID). */
    private final Map<String, RtlOrder> orderStore = new ConcurrentHashMap<>();

    public RtlOrderServiceImpl() {
        loadDemoOrders();
    }

    // ─────────────────────────────────────────────────────────
    // Public service methods
    // ─────────────────────────────────────────────────────────

    @Override
    public RtlOrderResponse createOrder(CreateRtlOrderRequest createRequest) {
        var lineItems = buildLineItems(createRequest);
        var subTotal  = calcSubTotal(lineItems);
        var taxAmt    = calcTax(subTotal);
        var shipCharge = calcShippingCharge(subTotal);

        var order = RtlOrder.builder()
                .orderNumber(generateOrderNumber())
                .customerId(createRequest.getCustomerId())
                .customerEmail(createRequest.getCustomerEmail())
                .customerName(createRequest.getCustomerName())
                .paymentMethod(createRequest.getPaymentMethod())
                .currencyCode(createRequest.getCurrencyCode())
                .orderNotes(createRequest.getOrderNotes())
                .lineItems(lineItems)
                .shippingAddress(mapToShippingAddress(createRequest))
                .taxAmount(taxAmt)
                .shippingCharge(shipCharge)
                .createdByUserId(createRequest.getCustomerId())
                .build();

        orderStore.put(order.getOrderId(), order);
        log.info("Order created: orderNumber={}, customerId={}, total={}{}",
                order.getOrderNumber(), order.getCustomerId(),
                order.getCurrencyCode(), order.getOrderTotal());
        return mapToOrderResponse(order);
    }

    @Override
    public Optional<RtlOrderResponse> fetchOrderById(String orderId) {
        return Optional.ofNullable(orderStore.get(orderId)).map(this::mapToOrderResponse);
    }

    @Override
    public Optional<RtlOrderResponse> fetchOrderByOrderNumber(String orderNumber) {
        return orderStore.values().stream()
                .filter(o -> o.getOrderNumber().equals(orderNumber))
                .findFirst()
                .map(this::mapToOrderResponse);
    }

    @Override
    public RtlPagedResponse<RtlOrderResponse> searchOrders(
            String customerId, RtlOrderStatus orderStatus, int pageNumber, int pageSize) {

        var filtered = orderStore.values().stream()
                .filter(o -> customerId == null || o.getCustomerId().equals(customerId))
                .filter(o -> orderStatus == null || o.getOrderStatus() == orderStatus)
                .sorted(Comparator.comparing(RtlOrder::getCreatedAt).reversed())
                .toList();

        long totalCount = filtered.size();
        var pagedItems = filtered.stream()
                .skip((long) (pageNumber - 1) * pageSize)
                .limit(pageSize)
                .map(this::mapToOrderResponse)
                .toList();

        return RtlPagedResponse.of(pagedItems, totalCount, pageNumber, pageSize);
    }

    @Override
    public Optional<RtlOrderResponse> updateOrderStatus(
            String orderId, UpdateRtlOrderStatusRequest updateRequest) {

        var order = orderStore.get(orderId);
        if (order == null) return Optional.empty();

        order.setOrderStatus(updateRequest.getOrderStatus());
        order.setUpdatedAt(Instant.now());
        if (updateRequest.getStatusChangeReason() != null)
            order.setOrderNotes(updateRequest.getStatusChangeReason());
        if (updateRequest.getOrderStatus() == RtlOrderStatus.SHIPPED)
            order.setShippedAt(Instant.now());
        if (updateRequest.getOrderStatus() == RtlOrderStatus.DELIVERED)
            order.setDeliveredAt(Instant.now());

        log.info("Order status updated: orderId={}, newStatus={}", orderId, updateRequest.getOrderStatus());
        return Optional.of(mapToOrderResponse(order));
    }

    @Override
    public boolean cancelOrder(String orderId, String cancellationReason) {
        var order = orderStore.get(orderId);
        if (order == null) return false;

        if (!order.getOrderStatus().isCancellable()) {
            log.warn("Cancel rejected — non-cancellable status: orderId={}, status={}",
                    orderId, order.getOrderStatus());
            return false;
        }

        order.setOrderStatus(RtlOrderStatus.CANCELLED);
        order.setOrderNotes("Cancellation reason: " + cancellationReason);
        order.setUpdatedAt(Instant.now());
        log.info("Order cancelled: orderId={}, reason={}", orderId, cancellationReason);
        return true;
    }

    @Override
    public RtlCustomerOrderSummary fetchCustomerOrderSummary(String customerId) {
        var customerOrders = orderStore.values().stream()
                .filter(o -> o.getCustomerId().equals(customerId))
                .toList();

        var lifetimeValue = customerOrders.stream()
                .filter(o -> o.getOrderStatus() != RtlOrderStatus.CANCELLED)
                .map(RtlOrder::getOrderTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new RtlCustomerOrderSummary(
                customerId,
                customerOrders.size(),
                (int) customerOrders.stream()
                        .filter(o -> !o.getOrderStatus().isTerminal()).count(),
                (int) customerOrders.stream()
                        .filter(o -> o.getOrderStatus() == RtlOrderStatus.DELIVERED).count(),
                (int) customerOrders.stream()
                        .filter(o -> o.getOrderStatus() == RtlOrderStatus.CANCELLED).count(),
                lifetimeValue
        );
    }

    // ─────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────

    private List<RtlOrderLineItem> buildLineItems(CreateRtlOrderRequest req) {
        return req.getLineItems().stream()
                .map(i -> RtlOrderLineItem.builder()
                        .productId(i.getProductId())
                        .productSku(i.getProductSku())
                        .productName(i.getProductName())
                        .orderedQty(i.getOrderedQty())
                        .unitSellingPrice(i.getUnitSellingPrice())
                        .lineDiscountAmount(i.getLineDiscountAmount())
                        .build())
                .toList();
    }

    private RtlShippingAddress mapToShippingAddress(CreateRtlOrderRequest req) {
        var addr = req.getShippingAddress();
        return RtlShippingAddress.builder()
                .addressLine1(addr.getAddressLine1())
                .addressLine2(addr.getAddressLine2())
                .city(addr.getCity())
                .stateProvince(addr.getStateProvince())
                .postalCode(addr.getPostalCode())
                .countryCode(addr.getCountryCode())
                .build();
    }

    private BigDecimal calcSubTotal(List<RtlOrderLineItem> items) {
        return items.stream().map(RtlOrderLineItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcTax(BigDecimal subTotal) {
        return subTotal.multiply(TAX_RATE_PERCENTAGE).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcShippingCharge(BigDecimal subTotal) {
        return subTotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : STANDARD_SHIPPING_CHARGE;
    }

    private String generateOrderNumber() {
        var datePart = DateTimeFormatter.ofPattern("yyyyMMdd")
                .format(java.time.ZonedDateTime.now(ZoneOffset.UTC));
        var seqPart = ThreadLocalRandom.current().nextInt(10000, 99999);
        return ORDER_NUMBER_PREFIX + "-" + datePart + "-" + seqPart;
    }

    private RtlOrderResponse mapToOrderResponse(RtlOrder o) {
        return RtlOrderResponse.builder()
                .orderId(o.getOrderId())
                .orderNumber(o.getOrderNumber())
                .customerId(o.getCustomerId())
                .customerEmail(o.getCustomerEmail())
                .customerName(o.getCustomerName())
                .orderStatus(o.getOrderStatus().name())
                .lineItems(o.getLineItems().stream().map(i -> RtlOrderLineItemResponse.builder()
                        .lineItemId(i.getLineItemId())
                        .productId(i.getProductId())
                        .productSku(i.getProductSku())
                        .productName(i.getProductName())
                        .orderedQty(i.getOrderedQty())
                        .unitSellingPrice(i.getUnitSellingPrice())
                        .lineDiscountAmount(i.getLineDiscountAmount())
                        .lineTotal(i.getLineTotal())
                        .build()).toList())
                .shippingAddress(RtlShippingAddressResponse.builder()
                        .addressLine1(o.getShippingAddress().getAddressLine1())
                        .addressLine2(o.getShippingAddress().getAddressLine2())
                        .city(o.getShippingAddress().getCity())
                        .stateProvince(o.getShippingAddress().getStateProvince())
                        .postalCode(o.getShippingAddress().getPostalCode())
                        .countryCode(o.getShippingAddress().getCountryCode())
                        .build())
                .subTotal(o.getSubTotal())
                .taxAmount(o.getTaxAmount())
                .shippingCharge(o.getShippingCharge())
                .orderTotal(o.getOrderTotal())
                .currencyCode(o.getCurrencyCode())
                .paymentMethod(o.getPaymentMethod().name())
                .orderNotes(o.getOrderNotes())
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .shippedAt(o.getShippedAt())
                .deliveredAt(o.getDeliveredAt())
                .build();
    }

    /** Seed two demo orders at startup so Swagger has data to explore. */
    private void loadDemoOrders() {
        var req1 = new CreateRtlOrderRequest();
        req1.setCustomerId("CUST-IN-00001");
        req1.setCustomerEmail("ravi.kumar@cntso-rtl.com");
        req1.setCustomerName("Ravi Kumar");
        req1.setPaymentMethod(RtlPaymentMethod.UPI);
        req1.setCurrencyCode("INR");
        var addr1 = new com.contoso.retail.ordersvc.model.request.RtlShippingAddressRequest();
        addr1.setAddressLine1("42 Anna Salai");
        addr1.setCity("Chennai");
        addr1.setStateProvince("Tamil Nadu");
        addr1.setPostalCode("600002");
        addr1.setCountryCode("IN");
        req1.setShippingAddress(addr1);
        var item1 = new com.contoso.retail.ordersvc.model.request.CreateRtlOrderLineItemRequest();
        item1.setProductId("PROD-IN-00001");
        item1.setProductSku("RTL-SHOE-BLK-42");
        item1.setProductName("Air Runner Pro - Black - Size 42");
        item1.setOrderedQty(1);
        item1.setUnitSellingPrice(new BigDecimal("4999.00"));
        req1.setLineItems(List.of(item1));
        createOrder(req1);

        var req2 = new CreateRtlOrderRequest();
        req2.setCustomerId("CUST-IN-00002");
        req2.setCustomerEmail("priya.nair@cntso-rtl.com");
        req2.setCustomerName("Priya Nair");
        req2.setPaymentMethod(RtlPaymentMethod.CREDIT_CARD);
        req2.setCurrencyCode("INR");
        var addr2 = new com.contoso.retail.ordersvc.model.request.RtlShippingAddressRequest();
        addr2.setAddressLine1("15 MG Road");
        addr2.setCity("Bengaluru");
        addr2.setStateProvince("Karnataka");
        addr2.setPostalCode("560001");
        addr2.setCountryCode("IN");
        req2.setShippingAddress(addr2);
        var item2 = new com.contoso.retail.ordersvc.model.request.CreateRtlOrderLineItemRequest();
        item2.setProductId("PROD-IN-00002");
        item2.setProductSku("RTL-TSHIRT-BLU-L");
        item2.setProductName("Contoso Classic Tee - Blue - L");
        item2.setOrderedQty(3);
        item2.setUnitSellingPrice(new BigDecimal("799.00"));
        item2.setLineDiscountAmount(new BigDecimal("200.00"));
        req2.setLineItems(List.of(item2));
        createOrder(req2);

        log.info("Demo orders loaded: count={}", orderStore.size());
    }
}
