package com.example.erp.controller;

import com.example.erp.config.JwtUtil;
import com.example.erp.entity.User;
import com.example.erp.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, UserRepository userRepository) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank String username, @NotBlank String password, String name, String role) {}
    public record ChangePasswordRequest(@NotBlank String username, @NotBlank String newPassword) {}
    public record UserInfo(Long id, String username, String name, String role) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req){
        Authentication auth;
        try{
            auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.username(), req.password())
            );
        }catch (BadCredentialsException e){
            return ResponseEntity.status(401).body(Map.of("message","用户名或密码错误"));
        }
        var user = userRepository.findByUsername(req.username()).orElseThrow();
        String token = jwtUtil.generateToken(user.getUsername(), Map.of(
                "role", user.getRole(),
                "name", user.getName()
        ));
        return ResponseEntity.ok(Map.of(
                "token", token,
                "username", user.getUsername(),
                "name", user.getName(),
                "role", user.getRole()
        ));
    }

    // 简单管理员注册员工接口，可以根据需要加权限保护
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req){
        if(userRepository.findByUsername(req.username()).isPresent()){
            return ResponseEntity.badRequest().body(Map.of("message","用户名已存在"));
        }
        User u = new User();
        u.setUsername(req.username());
        u.setPassword(encoder.encode(req.password()));
        u.setName(req.name());
        u.setRole(req.role() == null ? "staff" : req.role());
        userRepository.save(u);
        return ResponseEntity.ok(Map.of("id", u.getId()));
    }

    @GetMapping("/users")
    public ResponseEntity<?> listUsers(){
        var users = userRepository.findAll()
                .stream()
                .map(u -> new UserInfo(u.getId(), u.getUsername(), u.getName(), u.getRole()))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest req){
        User u = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        u.setPassword(encoder.encode(req.newPassword()));
        userRepository.save(u);
        return ResponseEntity.ok(Map.of("message","密码已更新"));
    }
}
