package com.clinica.dto;

import com.clinica.model.PrescriptionMedication;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class PrescriptionRequest {

    @NotNull
    private UUID patientId;
    @NotNull
    private UUID doctorId;
    @NotEmpty
    @Valid
    private List<PrescriptionMedication> medications;
}
