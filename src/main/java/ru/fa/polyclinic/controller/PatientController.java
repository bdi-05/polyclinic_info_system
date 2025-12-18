package ru.fa.polyclinic.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import ru.fa.polyclinic.entity.Patient;
import ru.fa.polyclinic.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // доступно всем авторизованным
    @GetMapping
    public String list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "name") String sort,
            Model model
    ) {
        model.addAttribute("patients", patientService.list(q, sort));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", sort);
        return "patients/list";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("patient", new Patient());
        model.addAttribute("mode", "create");
        return "patients/form";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public String create(@Valid @ModelAttribute("patient") Patient patient,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "create");
            return "patients/form";
        }
        patientService.create(patient);
        return "redirect:/patients";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("patient", patientService.getById(id));
        model.addAttribute("mode", "edit");
        return "patients/form";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("patient") Patient patient,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "patients/form";
        }
        patientService.update(id, patient);
        return "redirect:/patients";
    }

    // только ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        patientService.delete(id);
        return "redirect:/patients";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/simple";
    }
}