package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class PaymentService {
    private final Map<String, Payment> payments;
    private final OrderService orderService;
    private final PaymentGateway gateway;
    public PaymentService(OrderService orderService, PaymentGateway gateway) {
        this.payments = new LinkedHashMap<>();
        this.orderService = Objects.requireNonNull(orderService);
        this.gateway = Objects.requireNonNull(gateway);
    }
    public Payment startPayment(String customerId, String orderId) {
        Order order = orderService.getOrderForCustomer(customerId, orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT)
            throw new IllegalStateException("Use retryPayment for a failed order; paid orders are final.");
        if (payments.values().stream().anyMatch(p -> p.getOrderId().equals(orderId)
                && p.getStatus() == PaymentStatus.PENDING))
            throw new IllegalStateException("Payment already in progress.");
        Payment payment = new Payment(UUID.randomUUID().toString(), orderId, order.getTotalAmount());
        payments.put(payment.getId(), payment);
        try {
            PaymentResult result = gateway.requestPayment(payment);
            confirmPayment(payment.getId(), result);
        } catch (RuntimeException error) {
            if (payment.getStatus() == PaymentStatus.PENDING) {
                payment.markFailed();
                order.markPaymentFailed();
            }
            throw error;
        }
        return payment;
    }
    public void confirmPayment(String paymentId, PaymentResult result) {
        Payment payment = payments.get(paymentId);
        if (payment == null) throw new IllegalArgumentException("Payment not found.");
        if (payment.getStatus() != PaymentStatus.PENDING) throw new IllegalStateException("Payment already completed.");
        if (result == null || !paymentId.equals(result.getPaymentId()))
            throw new IllegalArgumentException("Payment result belongs to a different transaction.");
        // Order lookup is internal: this payment was created after customer access checks.
        // It is still found through a customer-specific service call with the original ID.
        Order order = orderService.findOrderForPayment(payment.getOrderId());
        if (order.getStatus() == OrderStatus.PAID) throw new IllegalStateException("Order already paid.");
        if (gateway.verifyPayment(payment, result)) {
            payment.markSuccessful(result.getGatewayReference());
            order.markPaid();
        } else if ("FAILED".equals(result.getMessage())) {
            payment.markFailed();
            order.markPaymentFailed();
        } else {
            payment.markUnverified();
            order.markPaymentFailed();
        }
    }
    public Payment retryPayment(String customerId, String orderId) {
        Order order = orderService.getOrderForCustomer(customerId, orderId);
        if (!order.canRetryPayment()) throw new IllegalStateException("Order is not eligible for retry.");
        Payment payment = new Payment(UUID.randomUUID().toString(), orderId, order.getTotalAmount());
        payments.put(payment.getId(), payment);
        try {
            confirmPayment(payment.getId(), gateway.requestPayment(payment));
        } catch (RuntimeException error) {
            if (payment.getStatus() == PaymentStatus.PENDING) {
                payment.markFailed();
                order.markPaymentFailed();
            }
            throw error;
        }
        return payment;
    }
    /** CLI-only control of a demonstration gateway; never connects to a bank. */
    public void setSimulationOutcome(String outcome) {
        if (!(gateway instanceof SimulatedPaymentGateway simulated))
            throw new IllegalStateException("Payment gateway is not simulated.");
        simulated.setNextOutcome(outcome);
    }
    public Payment getPayment(String paymentId) {
        Payment payment = payments.get(paymentId);
        if (payment == null) throw new IllegalArgumentException("Payment not found.");
        return payment;
    }
}
