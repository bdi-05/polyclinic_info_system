package ru.fa.polyclinic.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        // публичные
                        .requestMatchers("/login", "/register", "/css/**", "/error", "/access-denied").permitAll()

                        // ОБ АВТОРЕ — можно всем залогиненным
                        .requestMatchers("/about").authenticated()

                        // Админ — всё
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Пациенты
                        .requestMatchers("/patients/**").hasAnyRole("ADMIN", "REGISTRY")

                        // Врачи
                        .requestMatchers("/doctors/**").hasAnyRole("ADMIN", "REGISTRY")

                        // Записи
                        .requestMatchers("/appointments/**").hasAnyRole("ADMIN", "REGISTRY", "DOCTOR")

                        // Статистика
                        .requestMatchers("/stats/**").hasAnyRole("ADMIN", "REGISTRY", "DOCTOR")

                        // остальное — только после входа
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        // logout в Spring Security при CSRF — через POST
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}