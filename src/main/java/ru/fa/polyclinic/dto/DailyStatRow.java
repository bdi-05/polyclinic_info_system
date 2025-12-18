package ru.fa.polyclinic.dto;

import java.time.LocalDate;

public record DailyStatRow(
        LocalDate day,
        long total
) {}