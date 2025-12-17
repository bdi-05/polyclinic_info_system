package ru.fa.polyclinic.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.fa.polyclinic.entity.Role;
import ru.fa.polyclinic.entity.User;
import ru.fa.polyclinic.repository.RoleRepository;
import ru.fa.polyclinic.repository.UserRepository;
import ru.fa.polyclinic.util.Roles;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = createRoleIfNotExists(Roles.ADMIN);
        createRoleIfNotExists(Roles.REGISTRY);
        createRoleIfNotExists(Roles.DOCTOR);
        createRoleIfNotExists(Roles.PATIENT);

        // создаём администратора, если его нет
        String adminEmail = "admin@demo.ru";
        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);
            userRepository.save(admin);
        }
    }

    private Role createRoleIfNotExists(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));
    }
}