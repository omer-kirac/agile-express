package com.app.notification_service.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            String token = SecurityContextHolder.getContext().getAuthentication().getCredentials().toString();
            template.header("Authorization", "Bearer " + token);
        }
    }
}