package com.hidenseek.hide_n_seek_backend.realtime;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.server.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.*;

public class JwtHandshakeInterceptor implements HandshakeInterceptor {
    private final JwtDecoder decoder;

    public JwtHandshakeInterceptor(JwtDecoder decoder) {
        this.decoder = decoder;
    }

    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Map<String, Object> attributes) {
        String header = request.getHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) return false;
        try {
            Jwt jwt = decoder.decode(header.substring(7));
            attributes.put("userId", jwt.getSubject());
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler handler, Exception exception) {
    }
}
