package com.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ScheduleAppointmentRequest {

    @NotNull
    private UUID patientId;
    @NotBlank
    private String specialty;
    /** Fecha/hora ISO-8601 que debe coincidir con un slot del médico */
    @NotBlank
    private String date;
}
