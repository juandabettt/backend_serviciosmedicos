package com.clinica.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Data
public class LabExam {

    private UUID id;
    private UUID patientId;
    /** Valor almacenado como en API: hemogram, glucose, lipid_profile */
    private String type;
    private Map<String, Double> results = new HashMap<>();
    private Map<String, Object> referenceValues = new HashMap<>();
    private String status;
    private String date;
}
