package com.clinica.service;

import com.clinica.model.Patient;
import com.clinica.util.DataStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Registro y validación de pacientes sobre el almacén en memoria.
 */
@Service
public class PatientService {

    private final DataStore dataStore;

    public PatientService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public Patient register(Patient patient) {
        for (Patient existing : dataStore.getPatients().values()) {
            if (existing.getDocument() != null
                    && existing.getDocument().equalsIgnoreCase(patient.getDocument())) {
                throw new IllegalStateException("Document already registered");
            }
        }
        patient.setId(UUID.randomUUID());
        dataStore.getPatients().put(patient.getId(), patient);
        return patient;
    }

    public Patient findById(UUID id) {
        Patient p = dataStore.getPatients().get(id);
        if (p == null) {
            throw new RuntimeException("Patient not found");
        }
        return p;
    }

    /**
     * Devuelve alergias del paciente que entran en conflicto con los nombres de medicamentos.
     */
    public List<String> validateAllergies(UUID patientId, List<String> medicationNames) {
        Patient patient = findById(patientId);
        List<String> conflicts = new ArrayList<>();
        if (patient.getAllergies() == null || medicationNames == null) {
            return conflicts;
        }
        for (String med : medicationNames) {
            if (med == null || med.isBlank()) {
                continue;
            }
            String medLower = med.toLowerCase(Locale.ROOT);
            for (String allergy : patient.getAllergies()) {
                if (allergy == null || allergy.isBlank()) {
                    continue;
                }
                String aLower = allergy.toLowerCase(Locale.ROOT);
                if (medLower.contains(aLower) || aLower.contains(medLower)) {
                    conflicts.add(allergy);
                }
            }
        }
        return conflicts.stream().distinct().toList();
    }
}
