package com.app.auth_server.controller;

import com.app.auth_server.model.LdapUser;
import com.app.auth_server.model.UpdateRoleRequest;
import com.app.auth_server.service.LdapUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ldap")
public class LdapUserController {

    private final LdapUserService ldapUserService;

    public LdapUserController(LdapUserService ldapUserService) {
        this.ldapUserService = ldapUserService;
    }

    @PutMapping("/users/role")
    public ResponseEntity<LdapUser> updateUserRole(@RequestBody UpdateRoleRequest request) {
        LdapUser updatedUser = ldapUserService.updateUserRoleByEmail(request.getEmail(), request.getRole());
        return ResponseEntity.ok(updatedUser);
    }
}