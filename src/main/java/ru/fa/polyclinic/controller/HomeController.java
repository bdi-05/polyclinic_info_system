package ru.fa.polyclinic.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.fa.polyclinic.entity.Appointment;
import ru.fa.polyclinic.entity.Doctor;
import ru.fa.polyclinic.entity.Patient;
import ru.fa.polyclinic.repository.AppointmentRepository;
import ru.fa.polyclinic.repository.DoctorRepository;
import ru.fa.polyclinic.repository.PatientRepository;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class HomeController {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public HomeController(DoctorRepository doctorRepository,
                          PatientRepository patientRepository,
                          AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        String email = authentication != null ? authentication.getName() : "";
        model.addAttribute("email", email);

        // displayName — пока из email (до @). Если захочешь нормальное имя — сделаем связку user->patient/doctor.
        String displayName = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;
        model.addAttribute("displayName", displayName);

        // роль
        String role = authentication != null
                ? authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElse("")
                : "";
        model.addAttribute("role", role);

        // ближайшие записи (для DOCTOR и PATIENT)
        LocalDateTime now = LocalDateTime.now();

        if ("ROLE_DOCTOR".equals(role)) {
            Doctor doctor = doctorRepository.findByEmail(email).orElse(null);
            if (doctor != null) {
                List<Appointment> upcoming = appointmentRepository
                        .findTop5ByDoctorAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(doctor, now);
                model.addAttribute("upcomingAppointments", upcoming);
            }
        } else if ("ROLE_PATIENT".equals(role)) {
            Patient patient = patientRepository.findByEmail(email).orElse(null);
            if (patient != null) {
                List<Appointment> upcoming = appointmentRepository
                        .findTop5ByPatientAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(patient, now);
                model.addAttribute("upcomingAppointments", upcoming);
            }
        }

        return "home";
    }
}