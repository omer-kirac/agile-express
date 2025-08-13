package com.app.user_service.model;

import com.app.user_service.enums.LoginType;
import com.app.user_service.enums.Role;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_email", columnList = "email")
        }
)
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private Role role;

    private LoginType loginType;
}
