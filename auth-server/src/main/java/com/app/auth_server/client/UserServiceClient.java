package com.app.auth_server.client;

import com.app.auth_server.model.UserRegisterRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "user-service", url = "http://localhost:8085")
public interface UserServiceClient {

    @GetMapping("/users/exists")
    boolean existsByEmail(@RequestParam String email);

    @PostMapping("/users")
    void registerNewUser(@RequestBody UserRegisterRequest request);

    @GetMapping("/api/v1/users/email/{email}/id")
    Long getIdByEmail(@PathVariable String email);
}
