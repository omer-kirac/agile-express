package com.app.project_service.client;

import com.app.project_service.model.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "http://localhost:8085")
public interface UserServiceClient {
    
    @GetMapping("/api/v1/users/email/{email}")
    User getUserByEmail(@PathVariable String email);

    @GetMapping("/api/v1/users/{id}")
    User getUserById(@PathVariable Long id);
}