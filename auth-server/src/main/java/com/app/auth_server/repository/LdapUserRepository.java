package com.app.auth_server.repository;

import com.app.auth_server.model.LdapUser;
import org.springframework.data.ldap.repository.LdapRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;



@Repository
public interface LdapUserRepository extends LdapRepository<LdapUser> {

}

