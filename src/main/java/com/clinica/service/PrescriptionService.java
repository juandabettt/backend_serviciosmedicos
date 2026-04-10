package com.clinica.service;

import com.clinica.model.Prescription;
import com.clinica.util.DataStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Creación y consulta de prescripciones.
 */
@Service
public class PrescriptionService {

    private final DataStore dataStore;

    public PrescriptionService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public Prescription create(Prescription p) {
        p.setId(UUID.randomUUID());
        p.setDate(LocalDateTime.now().toString());
        dataStore.getPrescriptions().put(p.getId(), p);
        return p;
    }

    public List<Prescription> getByPatient(UUID patientId) {
        List<Prescription> list = new ArrayList<>();
        for (Prescription pr : dataStore.getPrescriptions().values()) {
            if (patientId.equals(pr.getPatientId())) {
                list.add(pr);
            }
        }
        return list;
    }
}
