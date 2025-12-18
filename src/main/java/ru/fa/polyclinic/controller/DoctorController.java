package ru.fa.polyclinic.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.fa.polyclinic.entity.Doctor;
import ru.fa.polyclinic.service.DoctorService;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // доступно всем авторизованным
    @GetMapping
    public String list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "name") String sort,
            Model model
    ) {
        model.addAttribute("doctors", doctorService.list(q, sort));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", sort);

        // оставляю как у тебя (doctor/list). Если папка называется иначе — скажешь.
        return "doctor/list";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("mode", "create");
        return "doctor/form";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public String create(@Valid @ModelAttribute("doctor") Doctor doctor,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "create");
            return "doctor/form";
        }
        doctorService.create(doctor);
        return "redirect:/doctors";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("doctor", doctorService.getById(id));
        model.addAttribute("mode", "edit");
        return "doctor/form";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("doctor") Doctor doctor,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "doctor/form";
        }
        doctorService.update(id, doctor);
        return "redirect:/doctors";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        doctorService.delete(id);
        return "redirect:/doctors";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/simple";
    }
}