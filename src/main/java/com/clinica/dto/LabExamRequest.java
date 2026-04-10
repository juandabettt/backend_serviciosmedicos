package com.clinica.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class LabExamRequest {

    @NotNull
    private UUID patientId;
    /** Tipos: hemogram, glucose, lipid_profile (también acepta hemograma, glicemia, perfil_lipidico) */
    @NotEmpty
    private List<String> examTypes;
}
