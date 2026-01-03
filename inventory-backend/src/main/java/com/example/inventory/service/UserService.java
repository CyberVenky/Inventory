package com.example.inventory.service;

import com.example.inventory.dto.CreateUserRequest;
import com.example.inventory.model.Role;
import com.example.inventory.model.User;
import com.example.inventory.repository.RoleRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional
    public User createUser(CreateUserRequest req, Set<String> roleNames) {
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setFullName(req.getFullName());
        u.setEmail(req.getEmail());
        Set<Role> roles = new HashSet<>();
        for (String rn : roleNames) {
            Role r = roleRepository.findByName(rn).orElseGet(() -> {
                Role newR = new Role(); newR.setName(rn); return roleRepository.save(newR);
            });
            roles.add(r);
        }
        u.setRoles(roles);
        return userRepository.save(u);
    }

    @Transactional
    public User assignRoles(Long userId, Set<String> roleNames) {
        User u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Set<Role> roles = roleNames.stream().map(rn -> roleRepository.findByName(rn).orElseGet(() -> { Role r = new Role(); r.setName(rn); return roleRepository.save(r);})).collect(Collectors.toSet());
        u.setRoles(roles);
        return userRepository.save(u);
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(oldPassword, u.getPassword())) {
            throw new RuntimeException("Old password does not match");
        }
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(u);
    }

    @Transactional
    public User setEnabled(Long userId, boolean enabled) {
        User u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        u.setEnabled(enabled);
        return userRepository.save(u);
    }
}
