package com.onlinestore.service;

import com.onlinestore.model.Payment;
import com.onlinestore.model.PaymentResult;

public interface PaymentGateway {
    PaymentResult requestPayment(Payment payment);
    boolean verifyPayment(Payment payment, PaymentResult result);
}
