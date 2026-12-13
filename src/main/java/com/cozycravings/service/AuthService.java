package com.cozycravings.service;

import java.util.Arrays;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.Role;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.UserRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User register(String name, String email, String phone, String password, Role role) {
        String normalized = email.trim().toLowerCase();
        if (users.findByEmail(normalized).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        return users.save(new User(name.trim(), normalized, phone, password, role));
    }

    // Plain-text comparison: for dummy local accounts only.
    public User login(String email, String password) {
        return users.findByEmail(email.trim().toLowerCase())
                .filter(u -> u.password.equals(password))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
    }

    public static String portalOf(Role role) {
        return switch (role) {
            case CUSTOMER -> "CUSTOMER";
            case KITCHEN, CASHIER -> "EMPLOYEE";
            case ADMIN -> "ADMIN";
        };
    }

    public User login(String email, String password, String portal) {
        User user = login(email, password);
        String actual = portalOf(user.role);
        if (!actual.equals(portal)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Please use the " + actual.toLowerCase() + " button to log in");
        }
        return user;
    }

    public User require(HttpSession session, Role... allowed) {
        Long id = (Long) session.getAttribute("userId");
        User user = id == null ? null : users.findById(id).orElse(null);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        if (allowed.length > 0 && !Arrays.asList(allowed).contains(user.role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        }
        return user;
    }
}
