package com.example.shop.service;
import com.example.shop.dto.Dtos.*;
import com.example.shop.entity.*;
import com.example.shop.exception.*;
import com.example.shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;

    public UserResponse create(CreateUserRequest r) {
        String email = r.email().toLowerCase();
        if (users.existsByEmail(email)) throw new ConflictException("Email already registered");
        User u = new User();
        u.setName(r.name());
        u.setEmail(email);
        u.setPassword(encoder.encode(r.password()));
        u.setRole(role(r.role()));
        return dto(users.save(u));
    }
    @Transactional(readOnly = true)
    public User current(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    @Transactional(readOnly = true)
    public List<UserResponse> list() { return users.findAll().stream().map(this::dto).toList(); }

    public UserResponse changeRole(Long id, RoleName name, String actor) {
        User u = other(id, actor);
        u.setRole(role(name));
        return dto(u);
    }
    public UserResponse setEnabled(Long id, boolean enabled, String actor) {
        User u = other(id, actor);
        u.setEnabled(enabled);
        return dto(u);
    }
    /** Stops a super admin from locking themselves out. */
    private User other(Long id, String actor) {
        User u = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (u.getEmail().equals(actor)) throw new ConflictException("You cannot change your own role or status");
        return u;
    }
    private Role role(RoleName name) {
        return roles.findByName(name).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }
    private UserResponse dto(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole().getName(), u.isEnabled());
    }
}
