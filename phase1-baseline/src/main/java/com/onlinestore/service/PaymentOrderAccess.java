package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.List;

public interface PaymentOrderAccess {
    Order getOrderForCustomer(String customerId, String orderId);
    Order findOrderForPayment(String orderId);
}
