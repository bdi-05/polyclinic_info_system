package ru.fa.polyclinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.fa.polyclinic.dto.AppointmentForm;
import ru.fa.polyclinic.entity.Appointment;
import ru.fa.polyclinic.service.AppointmentService;
import ru.fa.polyclinic.service.DoctorService;
import ru.fa.polyclinic.service.PatientService;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentController(AppointmentService appointmentService,
                                 PatientService patientService,
                                 DoctorService doctorService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("appointments", appointmentService.findAll());
        return "appointments/list";
    }

    // Добавление (форма)
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("appointmentForm", new AppointmentForm());
        model.addAttribute("patients", patientService.list(null, "name"));
        model.addAttribute("doctors", doctorService.list(null, "name"));

        model.addAttribute("isEdit", false);
        model.addAttribute("appointmentId", null);

        return "appointments/form";
    }

    // Добавление (сохранить)
    @PostMapping
    public String create(@ModelAttribute("appointmentForm") AppointmentForm form) {
        Appointment a = new Appointment();
        a.setPatient(patientService.getById(form.getPatientId()));
        a.setDoctor(doctorService.getById(form.getDoctorId()));
        a.setAppointmentDateTime(form.getAppointmentDateTime());
        a.setNote(form.getNote());

        appointmentService.create(a);
        return "redirect:/appointments";
    }

    // Редактирование (форма)
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Appointment a = appointmentService.getById(id);

        AppointmentForm form = new AppointmentForm();
        form.setPatientId(a.getPatient().getId());
        form.setDoctorId(a.getDoctor().getId());
        form.setAppointmentDateTime(a.getAppointmentDateTime());
        form.setNote(a.getNote());

        model.addAttribute("appointmentForm", form);
        model.addAttribute("patients", patientService.list(null, "name"));
        model.addAttribute("doctors", doctorService.list(null, "name"));

        model.addAttribute("isEdit", true);
        model.addAttribute("appointmentId", id);

        return "appointments/form";
    }

    // Редактирование (сохранить) — ВОТ ТУТ UPDATE
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("appointmentForm") AppointmentForm form) {

        Appointment updated = new Appointment();
        updated.setPatient(patientService.getById(form.getPatientId()));
        updated.setDoctor(doctorService.getById(form.getDoctorId()));
        updated.setAppointmentDateTime(form.getAppointmentDateTime());
        updated.setNote(form.getNote());

        appointmentService.update(id, updated);
        return "redirect:/appointments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return "redirect:/appointments";
    }
}