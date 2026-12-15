package com.project.reviewmoderation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.project.reviewmoderation.model.Role;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.UserRepository;

/** Creates the first MODERATOR at start-up (registration only creates USERs). */
@Component
public class ModeratorSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.moderator.name}") String name;
    @Value("${app.moderator.email}") String email;
    @Value("${app.moderator.password}") String password;

    public ModeratorSeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.existsByRole(Role.MODERATOR)) return;
        User m = new User();
        m.setName(name);
        m.setEmail(email.toLowerCase());
        m.setPassword(encoder.encode(password));
        m.setRole(Role.MODERATOR);
        users.save(m);
        System.out.println("Created default MODERATOR: " + email);
    }
}
