package com.project.reviewmoderation.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.project.reviewmoderation.model.Role;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.UserRepository;

@Configuration
public class ModeratorSeeder {
    @Bean
    @SuppressWarnings("unused")
    public CommandLineRunner createModerator(UserRepository users, PasswordEncoder encoder,
        @Value("${app.moderator.email:}") String email,
        @Value("${app.moderator.password:}") String password,
        @Value("${app.moderator.name:Project Moderator}") String name) {
        return args -> {
            if (email != null && !email.isBlank() && password != null && !password.isBlank()) {
                String normalizedEmail = email.trim().toLowerCase();
                if (!users.existsByEmail(normalizedEmail)) {
                    users.save(new User(name, normalizedEmail, encoder.encode(password), Role.MODERATOR));
                    System.out.println("Initial moderator account created: " + normalizedEmail);
                }
            }
        };
    }
}
