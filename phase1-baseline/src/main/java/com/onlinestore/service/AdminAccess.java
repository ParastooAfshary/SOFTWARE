package com.onlinestore.service;

import com.onlinestore.model.*;
import java.util.List;

public interface AdminAccess {
    User requireAdmin(String sessionId);
}
