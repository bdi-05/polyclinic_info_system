package ru.fa.polyclinic.repository.spec;

import org.springframework.data.jpa.domain.Specification;
import ru.fa.polyclinic.entity.Patient;

import java.time.LocalDate;

public final class PatientSpecifications {

    private PatientSpecifications() {}

    public static Specification<Patient> qLike(String q) {
        if (q == null || q.isBlank()) return null;
        String like = "%" + q.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("lastName")), like),
                cb.like(cb.lower(root.get("firstName")), like),
                cb.like(cb.lower(root.get("middleName")), like),
                cb.like(cb.lower(root.get("phone")), like),
                cb.like(cb.lower(root.get("email")), like),
                cb.like(cb.lower(root.get("policyNumber")), like)
        );
    }

    public static Specification<Patient> birthDateEquals(LocalDate date) {
        if (date == null) return null;
        return (root, query, cb) -> cb.equal(root.get("birthDate"), date);
    }
}