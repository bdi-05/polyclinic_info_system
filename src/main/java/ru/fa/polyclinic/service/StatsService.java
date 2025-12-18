package ru.fa.polyclinic.service;

import org.springframework.stereotype.Service;
import ru.fa.polyclinic.dto.DailyStatRow;
import ru.fa.polyclinic.dto.DoctorStatRow;
import ru.fa.polyclinic.dto.SpecializationStatRow;
import ru.fa.polyclinic.repository.AppointmentRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StatsService {

    private final AppointmentRepository appointmentRepository;

    public StatsService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public long totalAppointments() {
        return appointmentRepository.count();
    }

    public long countBetween(LocalDateTime from, LocalDateTime to) {
        return appointmentRepository.countByAppointmentDateTimeBetween(from, to);
    }

    public long upcoming(LocalDateTime now) {
        return appointmentRepository.countByAppointmentDateTimeAfter(now);
    }

    public long past(LocalDateTime now) {
        return appointmentRepository.countByAppointmentDateTimeBefore(now);
    }

    public List<DoctorStatRow> topDoctors(LocalDateTime from, LocalDateTime to, int limit) {
        return appointmentRepository.topDoctors(from, to).stream()
                .limit(limit)
                .map(r -> {
                    Long doctorId = (Long) r[0];
                    String last = (String) r[1];
                    String first = (String) r[2];
                    String middle = (String) r[3];
                    String spec = (String) r[4];
                    long total = (long) r[5];

                    String m = (middle == null || middle.isBlank()) ? "" : (" " + middle);
                    String name = (last == null ? "" : last) + " " + (first == null ? "" : first) + m;

                    return new DoctorStatRow(doctorId, name.trim(), spec, total);
                })
                .toList();
    }

    public List<SpecializationStatRow> topSpecializations(LocalDateTime from, LocalDateTime to, int limit) {
        return appointmentRepository.topSpecializations(from, to).stream()
                .limit(limit)
                .map(r -> new SpecializationStatRow((String) r[0], (long) r[1]))
                .toList();
    }

    public List<DailyStatRow> daily(LocalDateTime from, LocalDateTime to) {
        return appointmentRepository.dailyCounts(from, to).stream()
                .map(r -> {
                    LocalDate day;
                    if (r[0] instanceof Date d) day = d.toLocalDate();
                    else day = LocalDate.parse(r[0].toString());
                    long total = ((Number) r[1]).longValue();
                    return new DailyStatRow(day, total);
                })
                .toList();
    }
}