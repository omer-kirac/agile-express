package com.app.auth_server.service;

import com.app.auth_server.model.LdapUser;
import com.app.auth_server.model.UserRole;
import com.app.auth_server.repository.LdapUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.ldap.query.LdapQueryBuilder.query;

@Service
public class LdapUserService {
    private final LdapUserRepository ldapUserRepository;

    private final LdapTemplate ldapTemplate;

    public LdapUserService(LdapUserRepository ldapUserRepository, LdapTemplate ldapTemplate) {
        this.ldapUserRepository = ldapUserRepository;
        this.ldapTemplate = ldapTemplate;
    }

    public List<LdapUser> getAllUsers() {
        return ldapUserRepository.findAll();
    }

    public LdapUser getUserByUid(String uid) {
        List<LdapUser> users = ldapTemplate.find(
                query().where("uid").is(uid),
                LdapUser.class
        );

        return users.isEmpty() ? null : users.get(0);
    }

    public LdapUser getUserByEmail(String email) {
        List<LdapUser> users = ldapTemplate.find(
                query().where("mail").is(email),
                LdapUser.class
        );

        return users.isEmpty() ? null : users.get(0);
    }

    public LdapUser updateUserRole(String uid, UserRole newRole) {
        LdapUser user = getUserByUid(uid);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Kullanıcı bulunamadı");
        }

        user.setRole(newRole.name());
        ldapUserRepository.save(user);
        
        return user;
    }

    public LdapUser updateUserRoleByEmail(String email, UserRole newRole) {
        LdapUser user = getUserByEmail(email);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bu email adresi ile kullanıcı bulunamadı");
        }

        user.setRole(newRole.name());
        ldapUserRepository.save(user);
        
        return user;
    }
}
