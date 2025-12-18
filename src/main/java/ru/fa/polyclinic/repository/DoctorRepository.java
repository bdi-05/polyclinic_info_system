package ru.fa.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.polyclinic.entity.Doctor;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByEmail(String email);

    @Query("""
            select d
            from Doctor d
            where
                (:q is null or :q = '')
                or lower(d.lastName) like lower(concat('%', :q, '%'))
                or lower(d.firstName) like lower(concat('%', :q, '%'))
                or lower(coalesce(d.middleName, '')) like lower(concat('%', :q, '%'))
                or lower(d.specialization) like lower(concat('%', :q, '%'))
                or lower(coalesce(d.cabinet, '')) like lower(concat('%', :q, '%'))
                or coalesce(d.phone, '') like concat('%', :q, '%')
            """)
    List<Doctor> search(@Param("q") String q);
}