package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.List;

public interface CustomerOrderReader {
    List<Order> getCustomerOrders(String customerId);
}
