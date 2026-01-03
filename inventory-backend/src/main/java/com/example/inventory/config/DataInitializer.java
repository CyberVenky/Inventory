package com.example.inventory.config;

import com.example.inventory.model.Role;
import com.example.inventory.model.User;
import com.example.inventory.repository.RoleRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(new Role() {{ setName("ROLE_ADMIN"); setDescription("Administrator"); }}));
        Role staffRole = roleRepository.findByName("ROLE_STAFF").orElseGet(() -> roleRepository.save(new Role() {{ setName("ROLE_STAFF"); setDescription("Staff user"); }}));

        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setFullName("Administrator");
            Set<Role> roles = new HashSet<>(); roles.add(adminRole); admin.setRoles(roles);
            userRepository.save(admin);
            System.out.println("Created default admin user: admin / Admin@123");
        }
    }
}
