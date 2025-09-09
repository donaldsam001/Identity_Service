package com.example.demo.configuration;

import java.util.HashSet;

import com.example.demo.dto.enums.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder;

    static String username = "admin";

    @Bean
    @ConditionalOnProperty(
            prefix = "spring",
            value = "datasource.driverClassName",
            havingValue = "com.mysql.cj.jdbc.Driver")
    ApplicationRunner applicationRunner(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByUsername(username).isEmpty()) {
                var roles = new HashSet<String>();

                roles.add(Role.ADMIN.name());
                User user = User.builder()
                        .username(username)
                        .password(passwordEncoder.encode("admin"))
                        //                        .roles(new HashSet<>())
                        .build();
                userRepository.save(user);
            }
        };
    }
}
