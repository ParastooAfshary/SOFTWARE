package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.List;

public interface CartAccess {
    ShoppingCart getCart(String customerId);
}
