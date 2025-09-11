package com.example.demo.configuration;

import java.util.HashSet;

import com.example.demo.constant.PredefinedRole;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder;

    @NonFinal
    static final String username = "admin";

    @NonFinal
    static final String password = "admin";

    @Bean
    @ConditionalOnProperty(
            prefix = "spring",
            value = "datasource.driverClassName",
            havingValue = "com.mysql.cj.jdbc.Driver")
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
        log.info("Initializing application.....");
        return args -> {
            if (userRepository.findByUsername(username).isEmpty()) {
                roleRepository.save(Role.builder()
                        .name(PredefinedRole.USER_ROLE)
                        .description("User role")
                        .build());

                Role adminRole = roleRepository.save(Role.builder()
                        .name(PredefinedRole.ADMIN_ROLE)
                        .description("Admin role")
                        .build());

                var roles = new HashSet<Role>();
                roles.add(adminRole);

                User user = User.builder()
                        .username(username)
                        .password(passwordEncoder.encode(password))
                        .roles(roles)
                        .build();

                userRepository.save(user);
                log.warn("admin user has been created with default password: admin, please change it");
            }
            log.info("Application initialization completed .....");
        };
    }

    //    @Bean
    //    @ConditionalOnProperty(
    //            prefix = "spring",
    //            value = "datasource.driverClassName",
    //            havingValue = "com.mysql.cj.jdbc.Driver")
    //    ApplicationRunner applicationRunner(UserRepository userRepository) {
    //        return args -> {
    //            if (userRepository.findByUsername(username).isEmpty()) {
    //                var roles = new HashSet<String>();
    //
    //                roles.add(Role.ADMIN.name());
    //                User user = User.builder()
    //                        .username(username)
    //                        .password(passwordEncoder.encode("admin"))
    //                        //                        .roles(new HashSet<>())
    //                        .build();
    //                userRepository.save(user);
    //            }
    //        };
    //    }
}
