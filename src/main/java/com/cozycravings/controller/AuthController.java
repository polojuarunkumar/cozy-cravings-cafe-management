package com.cozycravings.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.Role;
import com.cozycravings.model.User;
import com.cozycravings.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Registration(@NotBlank String name, @NotBlank @Email String email,
                        @Pattern(regexp = "\\d{10}", message = "must be 10 digits") @NotNull String phone,
                        @NotNull @Size(min = 6) String password,
                        Role role, String accessCode) {}
    record Login(@NotBlank String email, @NotBlank String password, @NotBlank String portal) {}

    private final AuthService auth;
    private final String staffCode;
    private final String adminCode;

    public AuthController(AuthService auth, @Value("${app.staff-code}") String staffCode,
                          @Value("${app.admin-code}") String adminCode) {
        this.auth = auth;
        this.staffCode = staffCode;
        this.adminCode = adminCode;
    }

    @PostMapping("/register")
    User register(@Valid @RequestBody Registration r) {
        Role role = r.role() == null ? Role.CUSTOMER : r.role();
        String needed = switch (role) {
            case CUSTOMER -> null;
            case KITCHEN, CASHIER -> staffCode;
            case ADMIN -> adminCode;
        };
        if (needed != null && !needed.equals(r.accessCode())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wrong access code");
        }
        return auth.register(r.name(), r.email(), r.phone(), r.password(), role);
    }

    @PostMapping("/login")
    User login(@Valid @RequestBody Login l, HttpServletRequest request) {
        User user = auth.login(l.email(), l.password(), l.portal());
        request.getSession();
        request.changeSessionId();
        request.getSession().setAttribute("userId", user.id);
        return user;
    }

    @PostMapping("/logout")
    void logout(HttpSession session) {
        session.invalidate();
    }

    @GetMapping("/me")
    User me(HttpSession session) {
        return auth.require(session);
    }
}
