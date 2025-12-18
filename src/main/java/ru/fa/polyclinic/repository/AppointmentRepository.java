package ru.fa.polyclinic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.polyclinic.entity.Appointment;
import ru.fa.polyclinic.entity.Doctor;
import ru.fa.polyclinic.entity.Patient;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    long countByAppointmentDateTimeBetween(LocalDateTime from, LocalDateTime to);

    long countByAppointmentDateTimeAfter(LocalDateTime dt);

    long countByAppointmentDateTimeBefore(LocalDateTime dt);

    // Ближайшие записи врача
    List<Appointment> findTop5ByDoctorAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(
            Doctor doctor, LocalDateTime now
    );

    // Ближайшие записи пациента
    List<Appointment> findTop5ByPatientAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(
            Patient patient, LocalDateTime now
    );

    @Query("""
        select a.doctor.id, a.doctor.lastName, a.doctor.firstName, a.doctor.middleName, a.doctor.specialization, count(a)
        from Appointment a
        where a.appointmentDateTime >= :from and a.appointmentDateTime < :to
        group by a.doctor.id, a.doctor.lastName, a.doctor.firstName, a.doctor.middleName, a.doctor.specialization
        order by count(a) desc
    """)
    List<Object[]> topDoctors(@Param("from") LocalDateTime from,
                              @Param("to") LocalDateTime to);

    @Query("""
        select a.doctor.specialization, count(a)
        from Appointment a
        where a.appointmentDateTime >= :from and a.appointmentDateTime < :to
        group by a.doctor.specialization
        order by count(a) desc
    """)
    List<Object[]> topSpecializations(@Param("from") LocalDateTime from,
                                      @Param("to") LocalDateTime to);

    // Postgres: группировка по дню (cast timestamp -> date)
    @Query(value = """
        select cast(a.appointment_date_time as date) as day, count(*) as total
        from appointments a
        where a.appointment_date_time >= :from and a.appointment_date_time < :to
        group by cast(a.appointment_date_time as date)
        order by day
    """, nativeQuery = true)
    List<Object[]> dailyCounts(@Param("from") LocalDateTime from,
                               @Param("to") LocalDateTime to);
}