package com.app.project_service.model;

import lombok.Data;


@Data
public class User {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
}