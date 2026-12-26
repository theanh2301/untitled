package com.fruitstore.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Configuration
public class AuthSecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, TokenFilter tokenFilter,
                                                  org.springframework.core.env.Environment environment) throws Exception {
        boolean demo = List.of(environment.getActiveProfiles()).contains("demo");
        var rules = http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(b -> b.disable()).formLogin(f -> f.disable())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new org.springframework.security.web.authentication.HttpStatusEntryPoint(org.springframework.http.HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((request, response, exception) -> response.sendError(HttpServletResponse.SC_FORBIDDEN)));
        if (demo) rules.authorizeHttpRequests(a -> a.requestMatchers("/api/auth/me").authenticated().anyRequest().permitAll());
        else rules.authorizeHttpRequests(a -> a
            .requestMatchers("/api/auth/register", "/api/auth/login", "/api/guest/**").permitAll()
            .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/categories", "/api/products/**", "/api/shops/**").permitAll()
            .requestMatchers("/api/seller/**").hasRole("SELLER")
            .requestMatchers("/api/auth/me", "/api/me/**", "/api/cart/**", "/api/orders/**", "/api/shops/*/follow").authenticated()
            .anyRequest().authenticated());
        return rules.addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class).build();
    }

    public record AuthPrincipal(Integer id, String username, String email, String role) {}

    @org.springframework.stereotype.Component
    public static class TokenService {
        private final byte[] key;
        private final ObjectMapper mapper;
        public TokenService(@Value("${app.auth.jwt-secret:}") String secret, ObjectMapper mapper,
                            org.springframework.core.env.Environment environment) {
            boolean production = List.of(environment.getActiveProfiles()).contains("production");
            if (production && secret.length() < 32) throw new IllegalStateException("APP_AUTH_JWT_SECRET must contain at least 32 characters in production");
            if (secret.isBlank()) secret = "local-development-only-secret-change-before-deploy-32chars";
            if (secret.length() < 32) throw new IllegalStateException("JWT secret must contain at least 32 characters");
            this.key = secret.getBytes(StandardCharsets.UTF_8); this.mapper = mapper;
        }
        public String issue(AuthPrincipal user) {
            try {
                String head = enc(mapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
                String body = enc(mapper.writeValueAsBytes(Map.of("sub", user.id(), "username", user.username(), "email", user.email(), "role", user.role(), "exp", System.currentTimeMillis()/1000 + 86400)));
                String content = head + "." + body;
                return content + "." + enc(sign(content));
            } catch (Exception e) { throw new IllegalStateException("Could not issue access token", e); }
        }
        public AuthPrincipal verify(String token) {
            try {
                String[] parts = token.split("\\."); if (parts.length != 3) return null;
                String content = parts[0] + "." + parts[1];
                if (!MessageDigest.isEqual(sign(content), Base64.getUrlDecoder().decode(parts[2]))) return null;
                var claims = mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
                if (claims.path("exp").asLong() <= System.currentTimeMillis()/1000) return null;
                return new AuthPrincipal(claims.path("sub").asInt(), claims.path("username").asText(), claims.path("email").asText(), claims.path("role").asText());
            } catch (Exception e) { return null; }
        }
        private byte[] sign(String value) throws Exception { Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(key,"HmacSHA256")); return mac.doFinal(value.getBytes(StandardCharsets.UTF_8)); }
        private String enc(byte[] bytes) { return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
    }

    @org.springframework.stereotype.Component
    public static class TokenFilter extends OncePerRequestFilter {
        private final TokenService tokens;
        public TokenFilter(TokenService tokens) { this.tokens=tokens; }
        @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
            String header=request.getHeader(HttpHeaders.AUTHORIZATION);
            if (header != null && header.startsWith("Bearer ")) {
                AuthPrincipal p=tokens.verify(header.substring(7));
                if (p != null) org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(p, null, List.of(new SimpleGrantedAuthority("ROLE_"+p.role()))));
            }
            chain.doFilter(request,response);
        }
    }
}
