package com.example.inventory.controller;

import com.example.inventory.dto.CreateUserRequest;
import com.example.inventory.dto.UpdatePasswordRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.model.User;
import com.example.inventory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> listUsers() {
        List<UserResponse> res = userService.findAll().stream().map(u -> new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEnabled(), u.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet()))).collect(Collectors.toList());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication auth) {
        String username = auth.getName();
        User u = userService.findAll().stream().filter(x -> x.getUsername().equals(username)).findFirst().orElseThrow(() -> new RuntimeException("User not found"));
        UserResponse resp = new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEnabled(), u.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet()));
        return ResponseEntity.ok(resp);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest req, @RequestParam(value = "roles", required = false) Set<String> roles) {
        if (roles == null || roles.isEmpty()) roles = Set.of("ROLE_STAFF");
        User u = userService.createUser(req, roles);
        UserResponse resp = new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEnabled(), u.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet()));
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> assignRoles(@PathVariable Long id, @RequestBody Set<String> roles) {
        User u = userService.assignRoles(id, roles);
        UserResponse resp = new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEnabled(), u.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet()));
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> setEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        User u = userService.setEnabled(id, enabled);
        UserResponse resp = new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEnabled(), u.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet()));
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(Authentication auth, @Valid @RequestBody UpdatePasswordRequest req) {
        String username = auth.getName();
        User u = userService.findAll().stream().filter(x -> x.getUsername().equals(username)).findFirst().orElseThrow(() -> new RuntimeException("User not found"));
        userService.changePassword(u.getId(), req.getOldPassword(), req.getNewPassword());
        return ResponseEntity.ok("Password updated");
    }
}
