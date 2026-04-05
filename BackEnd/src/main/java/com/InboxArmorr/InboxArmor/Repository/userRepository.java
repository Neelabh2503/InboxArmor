package com.InboxArmorr.InboxArmor.Repository;

import com.InboxArmorr.InboxArmor.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface userRepository extends JpaRepository<User, Long> {
    Optional<User> findByRegisteredEmail(String registeredEmail);
    Optional<User> findByUserId(Long userId);
}
