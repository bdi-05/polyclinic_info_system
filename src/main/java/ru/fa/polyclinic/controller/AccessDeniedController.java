package ru.fa.polyclinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccessDeniedController {

    @GetMapping("/access-denied")
    public String denied(Model model) {
        model.addAttribute("title", "Доступ запрещён");
        model.addAttribute("activePage", "");
        return "error/access-denied";
    }
}