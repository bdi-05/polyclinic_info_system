package ru.fa.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.polyclinic.entity.Patient;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByEmail(String email);

    @Query("""
        select p
        from Patient p
        where
            (:q is null or :q = '')
            or lower(p.lastName) like lower(concat('%', :q, '%'))
            or lower(p.firstName) like lower(concat('%', :q, '%'))
            or lower(coalesce(p.middleName, '')) like lower(concat('%', :q, '%'))
            or coalesce(p.phone, '') like concat('%', :q, '%')
            or coalesce(p.policyNumber, '') like concat('%', :q, '%')
    """)
    List<Patient> search(@Param("q") String q);

    List<Patient> findAllByBirthDate(LocalDate birthDate);
}