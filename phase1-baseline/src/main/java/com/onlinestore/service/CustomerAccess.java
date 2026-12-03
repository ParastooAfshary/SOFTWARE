package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.List;

public interface CustomerAccess {
    User requireCustomer(String customerId);
}
