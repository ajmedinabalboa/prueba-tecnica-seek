package com.microservice.cliente.config.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para el manejo de tokens JWT.
 * Proporciona funcionalidades para validar y extraer información de tokens.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Component
@Slf4j
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Obtiene la clave secreta para firmar/verificar tokens.
     * 
     * @return Clave secreta
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extrae el username del token JWT.
     * 
     * @param token Token JWT
     * @return Username extraído del token
     */
    public String extractUsername(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("Error al extraer username del token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extrae los roles del token JWT.
     * 
     * @param token Token JWT
     * @return Lista de autoridades/roles
     */
    public Collection<? extends GrantedAuthority> extractAuthorities(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String roles = claims.get("roles", String.class);

            if (roles == null || roles.isEmpty()) {
                return List.of();
            }

            return Arrays.stream(roles.split(","))
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.trim()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error al extraer roles del token: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Extrae la fecha de expiración del token.
     * 
     * @param token Token JWT
     * @return Fecha de expiración
     */
    public Date extractExpiration(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("Error al extraer fecha de expiración del token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extrae todos los claims del token JWT.
     * 
     * @param token Token JWT
     * @return Claims del token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Verifica si el token ha expirado.
     * 
     * @param token Token JWT
     * @return true si el token ha expirado
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            log.error("Error al verificar expiración del token: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Valida el token JWT.
     * 
     * @param token    Token a validar
     * @param username Username esperado
     * @return true si el token es válido
     */
    public boolean isTokenValid(String token, String username) {
        try {
            String extractedUsername = extractUsername(token);
            return extractedUsername != null &&
                    extractedUsername.equals(username) &&
                    !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Error al validar token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Valida el token JWT sin verificar username.
     * 
     * @param token Token a validar
     * @return true si el token es válido
     */
    public boolean isTokenValid(String token) {
        try {
            String username = extractUsername(token);
            return username != null && !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Error al validar token: {}", e.getMessage());
            return false;
        }
    }
}