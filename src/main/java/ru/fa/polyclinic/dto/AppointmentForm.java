package ru.fa.polyclinic.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class AppointmentForm {

    @NotNull(message = "Выберите пациента")
    private Long patientId;

    @NotNull(message = "Выберите врача")
    private Long doctorId;

    @NotNull(message = "Укажите дату и время")
    @Future(message = "Дата приёма должна быть в будущем")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") // ВАЖНО для datetime-local
    private LocalDateTime appointmentDateTime;

    @Size(max = 500, message = "Комментарий слишком длинный (макс. 500 символов)")
    private String note;

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public LocalDateTime getAppointmentDateTime() { return appointmentDateTime; }
    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) { this.appointmentDateTime = appointmentDateTime; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}