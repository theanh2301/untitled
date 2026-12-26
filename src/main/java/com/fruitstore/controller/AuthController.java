package com.fruitstore.controller;

import com.fruitstore.config.AuthSecurityConfig.AuthPrincipal;
import com.fruitstore.config.AuthSecurityConfig.TokenService;
import com.fruitstore.entity.Role;
import com.fruitstore.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    @PersistenceContext private EntityManager em;
    private final PasswordEncoder passwords;
    private final TokenService tokens;
    public AuthController(PasswordEncoder passwords, TokenService tokens) { this.passwords=passwords; this.tokens=tokens; }

    public record RegisterRequest(String username, String email, String password, String fullName, String role) {}
    public record LoginRequest(String login, String password) {}

    @PostMapping("/register") @Transactional
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> register(@RequestBody RegisterRequest request) {
        if (request.username()==null || !request.username().matches("[A-Za-z0-9_.-]{3,100}")) throw bad("Tên đăng nhập cần 3–100 ký tự hợp lệ");
        String username=request.username().trim();
        String email=request.email()==null?"":request.email().trim().toLowerCase(Locale.ROOT);
        String fullName=request.fullName()==null?"":request.fullName().trim();
        if (!EMAIL.matcher(email).matches() || email.length()>150) throw bad("Email không hợp lệ");
        if (request.password()==null || request.password().length()<8 || request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw bad("Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte UTF-8");
        if (fullName.isBlank() || fullName.length()>150) throw bad("Họ tên không hợp lệ");
        if (exists("username", username) || exists("email", email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Tên đăng nhập hoặc email đã được sử dụng");
        String roleName=request.role()==null||request.role().isBlank()?"BUYER":request.role().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("BUYER","SELLER").contains(roleName)) throw bad("Vai trò chỉ có thể là BUYER hoặc SELLER");
        Role role=em.createQuery("select r from Role r where r.name=:name",Role.class).setParameter("name",roleName).setMaxResults(1).getResultStream().findFirst().orElseGet(() -> {
            Role created=new Role(); created.name=roleName; created.description="Tài khoản "+roleName; em.persist(created); return created;
        });
        User user=new User(); user.username=username; user.email=email; user.passwordHash=passwords.encode(request.password());
        user.fullName=fullName; user.role=role; user.active=true; em.persist(user); em.flush();
        return authResponse(user);
    }

    @PostMapping("/login") @Transactional
    public Map<String,Object> login(@RequestBody LoginRequest request) {
        if (request.login()==null || request.password()==null) throw unauthorized();
        String login=request.login().trim();
        var found=em.createQuery("select u from User u where lower(u.username)=:login or lower(u.email)=:login",User.class)
            .setParameter("login",login.toLowerCase(Locale.ROOT)).setMaxResults(1).getResultStream().findFirst().orElse(null);
        if (found==null || !Boolean.TRUE.equals(found.active) || !passwordMatches(request.password(),found)) throw unauthorized();
        return authResponse(found);
    }

    @GetMapping("/me") @Transactional
    public Map<String,Object> me(@org.springframework.security.core.annotation.AuthenticationPrincipal AuthPrincipal principal) {
        User user=em.find(User.class,principal.id());
        if (user==null || !Boolean.TRUE.equals(user.active)) throw unauthorized();
        return userView(user);
    }

    private boolean exists(String field,String value) {
        return em.createQuery("select count(u) from User u where lower(u."+field+")=:value",Long.class)
            .setParameter("value",value.toLowerCase(Locale.ROOT)).getSingleResult()>0;
    }
    private boolean passwordMatches(String raw, User user) {
        if (user.passwordHash!=null && user.passwordHash.startsWith("{noop}")) {
            boolean matches=java.security.MessageDigest.isEqual(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8),user.passwordHash.substring(6).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if (matches) user.passwordHash=passwords.encode(raw);
            return matches;
        }
        try { return passwords.matches(raw,user.passwordHash); } catch (IllegalArgumentException ex) { return false; }
    }
    private Map<String,Object> authResponse(User user) {
        var principal=new AuthPrincipal(user.id,user.username,user.email,user.role.name);
        Map<String,Object> result=new LinkedHashMap<>(); result.put("accessToken",tokens.issue(principal)); result.put("tokenType","Bearer");
        result.put("expiresIn",86400); result.put("user",userView(user)); return result;
    }
    private Map<String,Object> userView(User user) {
        Map<String,Object> result=new LinkedHashMap<>(); result.put("id",user.id); result.put("username",user.username);
        result.put("email",user.email); result.put("fullName",user.fullName); result.put("role",user.role.name); return result;
    }
    private ResponseStatusException bad(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST,message); }
    private ResponseStatusException unauthorized() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Thông tin đăng nhập không hợp lệ"); }
}
