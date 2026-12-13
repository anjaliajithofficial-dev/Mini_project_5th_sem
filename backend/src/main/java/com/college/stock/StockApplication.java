package com.college.stock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.college.stock.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
@EnableMethodSecurity
public class StockApplication {
    @Bean
    CommandLineRunner normalizeDemoPasswords(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            for (String email : java.util.List.of("gsssr@college.test", "ietw@college.test", "cse@college.test")) {
                users.findByEmail(email).ifPresent(user -> {
                    if (!encoder.matches("password", user.getPasswordHash())) {
                        user.setPasswordHash(encoder.encode("password"));
                        users.save(user);
                    }
                });
            }
        };
    }
    public static void main(String[] args) {
        SpringApplication.run(StockApplication.class, args);
    }
}
