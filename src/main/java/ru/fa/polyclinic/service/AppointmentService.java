package ru.fa.polyclinic.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.polyclinic.entity.Appointment;
import ru.fa.polyclinic.repository.AppointmentRepository;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Запись не найдена"));
    }

    @Transactional
    public Appointment create(Appointment appointment) {
        appointment.setId(null); // важно: точно новая запись
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment update(Long id, Appointment updated) {
        Appointment existing = getById(id);

        existing.setPatient(updated.getPatient());
        existing.setDoctor(updated.getDoctor());
        existing.setAppointmentDateTime(updated.getAppointmentDateTime());
        existing.setNote(updated.getNote());

        return appointmentRepository.save(existing); // будет UPDATE
    }

    @Transactional
    public void delete(Long id) {
        appointmentRepository.deleteById(id);
    }
}