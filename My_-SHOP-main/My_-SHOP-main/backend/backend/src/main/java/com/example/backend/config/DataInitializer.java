package com.example.backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.backend.model.Role;
import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User("admin", "Admin@123", Role.ADMIN));
                userRepository.save(new User("emp", "Emp@123", Role.EMPLOYEE));
            }

            userRepository.findByUsername("admin")
                    .filter(user -> "admin".equals(user.getPassword()))
                    .ifPresent(user -> {
                        user.setPassword("Admin@123");
                        userRepository.save(user);
                    });

            userRepository.findByUsername("emp")
                    .filter(user -> "emp".equals(user.getPassword()))
                    .ifPresent(user -> {
                        user.setPassword("Emp@123");
                        userRepository.save(user);
                    });
        };
    }
}
