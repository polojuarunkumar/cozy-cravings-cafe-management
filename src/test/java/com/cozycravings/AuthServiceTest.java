package com.cozycravings;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.cozycravings.model.Role;
import com.cozycravings.model.User;
import com.cozycravings.repoistory.UserRepository;
import com.cozycravings.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users;
    @InjectMocks AuthService service;
    User user = new User("Asha", "asha@test.local", "9876543210", "secret1", Role.CUSTOMER);

    @Test
    void logsInWithCorrectPassword() {
        when(users.findByEmail("asha@test.local")).thenReturn(Optional.of(user));
        assertSame(user, service.login("Asha@test.local", "secret1"));
    }

    @Test
    void rejectsWrongPassword() {
        when(users.findByEmail("asha@test.local")).thenReturn(Optional.of(user));
        assertThrows(ResponseStatusException.class, () -> service.login("asha@test.local", "nope"));
    }

    @Test
    void rejectsLoginThroughWrongPortal() {
        when(users.findByEmail("asha@test.local")).thenReturn(Optional.of(user));
        assertThrows(ResponseStatusException.class, () -> service.login("asha@test.local", "secret1", "ADMIN"));
        assertSame(user, service.login("asha@test.local", "secret1", "CUSTOMER"));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(users.findByEmail("asha@test.local")).thenReturn(Optional.of(user));
        assertThrows(ResponseStatusException.class,
                () -> service.register("A", "asha@test.local", "9876543210", "secret1", Role.CUSTOMER));
    }
}
