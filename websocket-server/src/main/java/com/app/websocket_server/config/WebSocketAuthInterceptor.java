package com.app.websocket_server.config;

import com.app.websocket_server.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
@Slf4j
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                 WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        String query = request.getURI().getQuery();
        String token = extractTokenFromQuery(query);
        
        log.info("WebSocket bağlantı isteği işleme");
        log.info("Sorgudan gelen token: {}", token != null ? "Mevcut" : "Mevcut değil");

        if (token != null) {
            try {
                if (jwtUtil.validateToken(token)) {
                    Authentication auth = jwtUtil.getAuthentication(token);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    attributes.put("user", auth.getPrincipal());
                    log.info("WebSocket kimlik doğrulaması kullanıcı için başarılı: {}", auth.getName());
                    return true;
                } else {
                    log.warn("WebSocket bağlantısında geçersiz token");
                    return false;
                }
            } catch (Exception e) {
                log.error("WebSocket kimlik doğrulaması sırasında hata", e);
                return false;
            }
        } else {
            log.warn("WebSocket bağlantı isteğinde token bulunamadı");
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                             WebSocketHandler wsHandler, Exception exception) {

    }

    private String extractTokenFromQuery(String query) {
        if (query != null) {
            return UriComponentsBuilder.newInstance().query(query)
                    .build()
                    .getQueryParams()
                    .getFirst("token");
        }
        return null;
    }
}