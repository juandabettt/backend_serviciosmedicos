package com.clinica.service;

import com.clinica.model.ClinicalHistory;
import com.clinica.util.DataStore;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Historia clínica por paciente (creación perezosa si no existe).
 */
@Service
public class ClinicalHistoryService {

    private final DataStore dataStore;

    public ClinicalHistoryService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public ClinicalHistory getHistory(UUID patientId) {
        return dataStore.getClinicalHistories().values().stream()
                .filter(h -> patientId.equals(h.getPatientId()))
                .findFirst()
                .orElseGet(() -> {
                    ClinicalHistory empty = new ClinicalHistory();
                    empty.setId(UUID.randomUUID());
                    empty.setPatientId(patientId);
                    dataStore.getClinicalHistories().put(empty.getId(), empty);
                    return empty;
                });
    }

    public void addConsultation(UUID patientId, ClinicalHistory.Consultation consultation) {
        ClinicalHistory h = getHistory(patientId);
        h.getConsultations().add(consultation);
    }
}
