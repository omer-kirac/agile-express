package com.app.search_service.client;

import com.app.search_service.model.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "user-service", url = "http://localhost:8085")
public interface UserClient {
    
    @GetMapping("/api/v1/users/{id}")
    User getUserById(@PathVariable Long id);
}
