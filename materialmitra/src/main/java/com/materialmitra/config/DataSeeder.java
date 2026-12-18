package com.materialmitra.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.materialmitra.entity.Role;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.verifier-email:verifier@test.com}")
    private String verifierEmail;

    @Value("${app.seed.verifier-password:}")
    private String verifierPassword;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (verifierPassword == null || verifierPassword.isBlank()) {
            log.info("No seed verifier password configured, skipping verifier creation");
            return;
        }
        String email = verifierEmail.trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User verifier = new User();
        verifier.setName("Network Verifier");
        verifier.setEmail(email);
        verifier.setPasswordHash(passwordEncoder.encode(verifierPassword));
        verifier.setRole(Role.VERIFIER);
        userRepository.save(verifier);
        log.info("Seed verifier account created: {}", email);
    }
}