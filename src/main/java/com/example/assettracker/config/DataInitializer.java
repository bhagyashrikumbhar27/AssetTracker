package com.example.assettracker.config;

import com.example.assettracker.model.Role;
import com.example.assettracker.model.User;
import com.example.assettracker.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner run(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Create Admin user
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setEmail("admin@example.com");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);

            // Create Store Manager user
            User storeManager = new User();
            storeManager.setUsername("manager");
            storeManager.setPassword(passwordEncoder.encode("password"));
            storeManager.setEmail("manager@example.com");
            storeManager.setRole(Role.STORE_MANAGER);
            userRepository.save(storeManager);

            // Create Employee user
            User employee = new User();
            employee.setUsername("employee");
            employee.setPassword(passwordEncoder.encode("password"));
            employee.setEmail("employee@example.com");
            employee.setRole(Role.EMPLOYEE);
            userRepository.save(employee);
        };
    }
}
