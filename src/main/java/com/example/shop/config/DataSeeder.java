package com.example.shop.config;
import com.example.shop.dto.Dtos.CreateUserRequest;
import com.example.shop.entity.*;
import com.example.shop.repository.*;
import com.example.shop.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(RoleRepository roles, UserRepository users, UserService userService,
            @Value("${app.super-admin.email}") String email, @Value("${app.super-admin.password}") String password) {
        return args -> {
            for (RoleName name : RoleName.values()) {
                if (roles.findByName(name).isEmpty()) {
                    Role role = new Role();
                    role.setName(name);
                    roles.save(role);
                }
            }
            if (!users.existsByEmail(email.toLowerCase())) {
                userService.create(new CreateUserRequest("Super Admin", email, password, RoleName.SUPER_ADMIN));
            }
        };
    }
}
