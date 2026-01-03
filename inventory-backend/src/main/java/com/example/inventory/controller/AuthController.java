package com.example.inventory.controller;

import com.example.inventory.dto.LoginRequest;
import com.example.inventory.dto.LoginResponse;
import com.example.inventory.model.Role;
import com.example.inventory.model.User;
import com.example.inventory.repository.RefreshTokenRepository;
import com.example.inventory.repository.RoleRepository;
import com.example.inventory.repository.UserRepository;
import com.example.inventory.security.JwtUtil;
import com.example.inventory.service.RefreshTokenService;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            var auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            var userDetails = (org.springframework.security.core.userdetails.User) auth.getPrincipal();
            final String token = jwtUtil.generateToken(userDetails);
            // create refresh token
            com.example.inventory.model.User u = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
            com.example.inventory.model.RefreshToken rt = refreshTokenService.createRefreshToken(u);
            return ResponseEntity.ok(new LoginResponse(token, "Bearer", rt.getToken()));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }
    }

    @Autowired
    private com.example.inventory.service.RefreshTokenService refreshTokenService;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestParam String refreshToken) {
        var rtOpt = refreshTokenService.findByToken(refreshToken);
        rtOpt.ifPresent(rt -> refreshTokenRepository.delete(rt));
        return ResponseEntity.ok("Logged out");
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestParam String refreshToken) {
        var rt = refreshTokenService.findByToken(refreshToken).orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        refreshTokenService.verifyExpiration(rt);
        var user = rt.getUser();
        var authorities = user.getRoles().stream().map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName())).collect(Collectors.toList());
        org.springframework.security.core.userdetails.User userDetails = new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), authorities);
        final String token = jwtUtil.generateToken(userDetails);
        return ResponseEntity.ok(new LoginResponse(token, "Bearer", rt.getToken()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // assign default role
        Role staff = roleRepository.findByName("ROLE_STAFF").orElseGet(() -> {
            Role r = new Role(); r.setName("ROLE_STAFF"); r.setDescription("Default staff role"); return roleRepository.save(r);
        });
        Set<Role> roles = new HashSet<>(); roles.add(staff); user.setRoles(roles);
        userRepository.save(user);
        return ResponseEntity.ok("User registered");
    }
}