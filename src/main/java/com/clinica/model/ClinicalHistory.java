package com.clinica.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class ClinicalHistory {

    private UUID id;
    private UUID patientId;
    private List<Consultation> consultations = new ArrayList<>();
    private List<String> allergies = new ArrayList<>();

    @Data
    public static class Consultation {
        private String date;
        private String diagnosis;
        private String doctorName;
        private String notes;
    }
}
