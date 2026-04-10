package com.clinica.model;

import lombok.Data;

import java.util.UUID;

@Data
public class Appointment {

    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private String specialty;
    /** Fecha/hora en ISO-8601 */
    private String dateTime;
    private AppointmentStatus status;
    private String reminder;
}
