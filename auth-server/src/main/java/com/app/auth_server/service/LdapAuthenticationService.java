package com.app.auth_server.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.directory.DirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import javax.naming.NamingEnumeration;

@Service
public class LdapAuthenticationService {

    private static final Logger logger = LoggerFactory.getLogger(LdapAuthenticationService.class);
    private final LdapContextSource contextSource;

    public LdapAuthenticationService(LdapContextSource contextSource) {
        this.contextSource = contextSource;
    }

    public boolean authenticate(String uid, String password) {
        try {
            logger.info("Kimlik doğrulama başlatılıyor - UID: {}", uid);
            logger.debug("LDAP Context Source URL: {}", contextSource.getUrls()[0]);
            

            DirContext ctx = contextSource.getContext(contextSource.getUserDn(), contextSource.getPassword());
            logger.debug("Admin bağlantısı başarılı");
            
            SearchControls searchControls = new SearchControls();
            searchControls.setSearchScope(SearchControls.SUBTREE_SCOPE);
            searchControls.setReturningAttributes(new String[]{"uid", "cn", "dn"});
            
            String searchFilter = "(uid=" + uid + ")";
            logger.debug("Arama filtresi: {}", searchFilter);
            

            NamingEnumeration<SearchResult> results = ctx.search("", searchFilter, searchControls);

            if (!results.hasMore()) {
                logger.error("Kullanıcı bulunamadı: {}", uid);
                return false;
            }

            SearchResult result = results.next();
            String userDn = result.getNameInNamespace();
            
            logger.info("Kullanıcı DN bulundu: {}", userDn);
            

            DirContext authCtx = null;
            try {
                logger.debug("Kullanıcı kimlik doğrulaması deneniyor - DN: {}", userDn);
                authCtx = contextSource.getContext(userDn, password);
                logger.info("Kimlik doğrulama başarılı: {}", uid);
                return true;
            } catch (Exception e) {
                logger.error("Kimlik doğrulama başarısız: {} - Hata: {}", uid, e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                if (authCtx != null) {
                    authCtx.close();
                }
                ctx.close();
            }

        } catch (Exception e) {
            logger.error("LDAP işlemi sırasında hata: {} - Detay: {}", e.getMessage(), e.getClass().getName());
            e.printStackTrace();
            return false;
        }
    }
}
