package ru.fa.polyclinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.fa.polyclinic.service.StatsService;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public String stats(
            @RequestParam(name = "days", required = false, defaultValue = "7") int days,
            Model model
    ) {
        if (days != 7 && days != 14 && days != 30) days = 7;

        // Период = ближайшие N дней (вперёд), потому что Appointment имеет @Future
        LocalDateTime from = LocalDate.now().atStartOfDay();
        LocalDateTime to = LocalDate.now().plusDays(days).atStartOfDay();
        LocalDateTime now = LocalDateTime.now();

        long totalAppointments = statsService.countBetween(from, to);

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrowStart = LocalDate.now().plusDays(1).atStartOfDay();
        long todayAppointments = statsService.countBetween(todayStart, tomorrowStart);

        long upcomingAppointments = statsService.countBetween(now, to);

        // прошедшие внутри выбранного периода (обычно 0 из-за @Future, но пусть будет логика)
        long pastAppointments = now.isAfter(from) ? statsService.countBetween(from, now) : 0;

        model.addAttribute("activePage", "stats");
        model.addAttribute("title", "Статистика");

        model.addAttribute("days", days);
        model.addAttribute("from", from);
        model.addAttribute("to", to);

        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("todayAppointments", todayAppointments);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        model.addAttribute("pastAppointments", pastAppointments);

        model.addAttribute("daily", statsService.daily(from, to));
        model.addAttribute("topDoctors", statsService.topDoctors(from, to, 10));
        model.addAttribute("topSpecs", statsService.topSpecializations(from, to, 10));

        return "stats/index";
    }
}