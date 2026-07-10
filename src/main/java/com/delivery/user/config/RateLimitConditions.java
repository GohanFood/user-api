package com.delivery.user.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component("rateLimitConditions")
public class RateLimitConditions {

    public boolean isLoginEndpoint() {
        return true;
    }

    public boolean isCreateUserEndpoint() {
        return true;
    }

    public boolean isChangePasswordEndpoint() {
        return true;
    }

    public boolean isDeleteUserEndpoint() {
        return true;
    }

    public boolean isAdminSearchEndpoint() {
        return true;
    }

    public boolean isDefaultEndpoint() {
        return true;
    }
}
