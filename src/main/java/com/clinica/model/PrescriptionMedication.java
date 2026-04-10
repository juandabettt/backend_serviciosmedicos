package com.clinica.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Línea de medicamento en una prescripción (antes clase interna; clase propia para evitar
 * conflictos de generación de Lombok con {@link Prescription}).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionMedication {

    @NotBlank
    private String name;
    @NotBlank
    private String dose;
    @NotBlank
    private String duration;
}
