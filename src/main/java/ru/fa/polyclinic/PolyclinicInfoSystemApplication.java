package ru.fa.polyclinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;




@SpringBootApplication
public class PolyclinicInfoSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolyclinicInfoSystemApplication.class, args);
    }
}