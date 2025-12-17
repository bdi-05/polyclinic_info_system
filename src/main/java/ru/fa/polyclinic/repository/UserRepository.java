package ru.fa.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.polyclinic.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
}