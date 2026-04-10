package com.clinica.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class Doctor {

    private UUID id;
    private String name;
    /** Especialidad como texto en inglés, p. ej. "Cardiology" */
    private String specialty;
    /** Horarios libres en ISO-8601 */
    private List<String> availableSlots = new ArrayList<>();
}
