package ru.fa.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.polyclinic.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}