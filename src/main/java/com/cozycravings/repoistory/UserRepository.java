package com.cozycravings.repoistory;

import com.cozycravings.model.Role;
import com.cozycravings.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRoleNot(Role role);
    long countByRole(Role role);
}
