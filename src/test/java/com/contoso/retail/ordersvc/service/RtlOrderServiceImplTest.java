package com.contoso.retail.ordersvc.service;

import com.contoso.retail.ordersvc.model.entity.RtlOrderStatus;
import com.contoso.retail.ordersvc.model.entity.RtlPaymentMethod;
import com.contoso.retail.ordersvc.model.request.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link RtlOrderServiceImpl}.
 *
 * <p>Test class naming: {ClassUnderTest}Test
 * <p>Test method naming: {methodName}_should{ExpectedBehavior}_when{Condition}
 * <p>Nested class naming: {MethodGroup}Tests
 */
@DisplayName("RtlOrderServiceImpl — unit tests")
class RtlOrderServiceImplTest {

    private RtlOrderServiceImpl rtlOrderService;

    @BeforeEach
    void setUpRtlOrderService() {
        rtlOrderService = new RtlOrderServiceImpl();
    }

    // ── Test data builder ──────────────────────────────────

    private CreateRtlOrderRequest buildValidCreateOrderRequest() {
        var lineItem = new CreateRtlOrderLineItemRequest();
        lineItem.setProductId("PROD-IN-99999");
        lineItem.setProductSku("RTL-SHOE-WHT-41");
        lineItem.setProductName("Test Runner - White - Size 41");
        lineItem.setOrderedQty(2);
        lineItem.setUnitSellingPrice(new BigDecimal("2500.00"));
        lineItem.setLineDiscountAmount(BigDecimal.ZERO);

        var shippingAddress = new RtlShippingAddressRequest();
        shippingAddress.setAddressLine1("100 Test Street");
        shippingAddress.setCity("Chennai");
        shippingAddress.setStateProvince("Tamil Nadu");
        shippingAddress.setPostalCode("600001");
        shippingAddress.setCountryCode("IN");

        var createRequest = new CreateRtlOrderRequest();
        createRequest.setCustomerId("CUST-IN-TEST-001");
        createRequest.setCustomerEmail("test.user@cntso-rtl.com");
        createRequest.setCustomerName("Test User");
        createRequest.setPaymentMethod(RtlPaymentMethod.UPI);
        createRequest.setCurrencyCode("INR");
        createRequest.setLineItems(List.of(lineItem));
        createRequest.setShippingAddress(shippingAddress);
        return createRequest;
    }

    // ── Test groups ────────────────────────────────────────

    @Nested
    @DisplayName("createOrder tests")
    class CreateOrderTests {

        @Test
        @DisplayName("createOrder_shouldReturnOrderWithCntsoRtlOrderNumber_whenValidRequest")
        void createOrder_shouldReturnOrderWithCntsoRtlOrderNumber_whenValidRequest() {
            var response = rtlOrderService.createOrder(buildValidCreateOrderRequest());

            assertThat(response.getOrderId()).isNotBlank();
            assertThat(response.getOrderNumber()).startsWith("CNTSO-RTL-");
            assertThat(response.getOrderStatus()).isEqualTo("PENDING");
            assertThat(response.getCurrencyCode()).isEqualTo("INR");
        }

        @Test
        @DisplayName("createOrder_shouldCalcCorrectTotals_whenItemsProvided")
        void createOrder_shouldCalcCorrectTotals_whenItemsProvided() {
            // subTotal = 2 × 2500.00 = 5000.00
            // taxAmount = 5000.00 × 8% = 400.00
            // shippingCharge = 0.00 (free over 1000)
            // orderTotal = 5400.00
            var response = rtlOrderService.createOrder(buildValidCreateOrderRequest());

            assertThat(response.getSubTotal()).isEqualByComparingTo("5000.00");
            assertThat(response.getTaxAmount()).isEqualByComparingTo("400.00");
            assertThat(response.getShippingCharge()).isEqualByComparingTo("0.00");
            assertThat(response.getOrderTotal()).isEqualByComparingTo("5400.00");
        }

        @Test
        @DisplayName("createOrder_shouldApplyStandardShippingCharge_whenSubTotalBelowThreshold")
        void createOrder_shouldApplyStandardShippingCharge_whenSubTotalBelowThreshold() {
            var req = buildValidCreateOrderRequest();
            req.getLineItems().get(0).setUnitSellingPrice(new BigDecimal("200.00"));
            req.getLineItems().get(0).setOrderedQty(1);

            var response = rtlOrderService.createOrder(req);

            assertThat(response.getShippingCharge()).isEqualByComparingTo("99.00");
        }
    }

    @Nested
    @DisplayName("fetchOrderById tests")
    class FetchOrderByIdTests {

        @Test
        @DisplayName("fetchOrderById_shouldReturnOrder_whenOrderExists")
        void fetchOrderById_shouldReturnOrder_whenOrderExists() {
            var created = rtlOrderService.createOrder(buildValidCreateOrderRequest());
            var fetched = rtlOrderService.fetchOrderById(created.getOrderId());

            assertThat(fetched).isPresent();
            assertThat(fetched.get().getOrderNumber()).isEqualTo(created.getOrderNumber());
        }

        @Test
        @DisplayName("fetchOrderById_shouldReturnEmpty_whenOrderDoesNotExist")
        void fetchOrderById_shouldReturnEmpty_whenOrderDoesNotExist() {
            var result = rtlOrderService.fetchOrderById("non-existent-uuid");
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("updateOrderStatus tests")
    class UpdateOrderStatusTests {

        @Test
        @DisplayName("updateOrderStatus_shouldSetShippedAt_whenStatusChangedToShipped")
        void updateOrderStatus_shouldSetShippedAt_whenStatusChangedToShipped() {
            var created = rtlOrderService.createOrder(buildValidCreateOrderRequest());
            var updateReq = new UpdateRtlOrderStatusRequest();
            updateReq.setOrderStatus(RtlOrderStatus.SHIPPED);

            var updated = rtlOrderService.updateOrderStatus(created.getOrderId(), updateReq);

            assertThat(updated).isPresent();
            assertThat(updated.get().getOrderStatus()).isEqualTo("SHIPPED");
            assertThat(updated.get().getShippedAt()).isNotNull();
        }
    }

    @Nested
    @DisplayName("cancelOrder tests")
    class CancelOrderTests {

        @Test
        @DisplayName("cancelOrder_shouldSucceed_whenOrderIsPending")
        void cancelOrder_shouldSucceed_whenOrderIsPending() {
            var created = rtlOrderService.createOrder(buildValidCreateOrderRequest());
            boolean wasCancelled = rtlOrderService.cancelOrder(created.getOrderId(), "Customer request");

            assertThat(wasCancelled).isTrue();
            var fetched = rtlOrderService.fetchOrderById(created.getOrderId());
            assertThat(fetched.get().getOrderStatus()).isEqualTo("CANCELLED");
        }

        @Test
        @DisplayName("cancelOrder_shouldFail_whenOrderIsShipped")
        void cancelOrder_shouldFail_whenOrderIsShipped() {
            var created = rtlOrderService.createOrder(buildValidCreateOrderRequest());
            var updateReq = new UpdateRtlOrderStatusRequest();
            updateReq.setOrderStatus(RtlOrderStatus.SHIPPED);
            rtlOrderService.updateOrderStatus(created.getOrderId(), updateReq);

            boolean wasCancelled = rtlOrderService.cancelOrder(created.getOrderId(), "Too late");
            assertThat(wasCancelled).isFalse();
        }
    }

    @Nested
    @DisplayName("fetchCustomerOrderSummary tests")
    class FetchCustomerOrderSummaryTests {

        @Test
        @DisplayName("fetchCustomerOrderSummary_shouldReturnCorrectCounts_whenOrdersExist")
        void fetchCustomerOrderSummary_shouldReturnCorrectCounts_whenOrdersExist() {
            var req = buildValidCreateOrderRequest();
            req.setCustomerId("CUST-IN-SUMMARY-001");
            req.setCustomerEmail("summary@cntso-rtl.com");
            rtlOrderService.createOrder(req);

            var summary = rtlOrderService.fetchCustomerOrderSummary("CUST-IN-SUMMARY-001");

            assertThat(summary.customerId()).isEqualTo("CUST-IN-SUMMARY-001");
            assertThat(summary.totalOrderCount()).isGreaterThanOrEqualTo(1);
            assertThat(summary.lifetimeOrderValue()).isPositive();
        }
    }
}
