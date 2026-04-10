package com.clinica.model;

import java.util.Locale;

/**
 * Tipos de examen de laboratorio.
 * README: hemograma, glicemia, perfil_lipidico — aquí en inglés en código.
 */
public enum LabExamType {
    HEMOGRAM,
    GLUCOSE,
    LIPID_PROFILE;

    /**
     * Resuelve el tipo desde la API (acepta inglés o sinónimos del README en español).
     */
    public static LabExamType fromApiString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Exam type is required");
        }
        String s = raw.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        return switch (s) {
            case "hemogram", "hemograma" -> HEMOGRAM;
            case "glucose", "glicemia" -> GLUCOSE;
            case "lipid_profile", "perfil_lipidico", "lipid profile" -> LIPID_PROFILE;
            default -> throw new IllegalArgumentException("Unknown exam type: " + raw);
        };
    }

    /** Nombre estable para persistencia y respuesta JSON. */
    public String toApiValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}
