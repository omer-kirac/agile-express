package com.app.auth_server.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class JwtResponse {
    public JwtResponse(String token) {
        this.token = token;
    }

    public JwtResponse() {
    }

    @JsonProperty("token")
    private String token;
}
