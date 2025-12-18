package ru.fa.polyclinic.dto;

public record DoctorStatRow(
        Long doctorId,
        String doctorName,
        String specialization,
        long total
) {}