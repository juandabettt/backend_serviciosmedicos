package com.clinica.service;

import com.clinica.model.LabExam;
import com.clinica.model.LabExamType;
import com.clinica.util.DataStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Simulación de resultados de laboratorio y persistencia en memoria.
 */
@Service
public class LaboratoryService {

    private static final Random RANDOM = new Random();

    private final DataStore dataStore;

    public LaboratoryService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public LabExam requestExam(UUID patientId, String typeRaw) {
        LabExamType type = LabExamType.fromApiString(typeRaw);
        LabExam exam = new LabExam();
        exam.setId(UUID.randomUUID());
        exam.setPatientId(patientId);
        exam.setType(type.toApiValue());
        exam.setDate(LocalDateTime.now().toString());

        boolean outOfRange = RANDOM.nextDouble() < 0.30;

        switch (type) {
            case HEMOGRAM -> fillHemogram(exam, outOfRange);
            case GLUCOSE -> fillGlucose(exam, outOfRange);
            case LIPID_PROFILE -> fillLipidProfile(exam, outOfRange);
        }

        dataStore.getLabExams().put(exam.getId(), exam);
        return exam;
    }

    private void fillHemogram(LabExam exam, boolean outOfRange) {
        double hgb = outOfRange ? (RANDOM.nextBoolean() ? 10.5 : 18.0) : (12 + RANDOM.nextDouble() * 5);
        double hct = outOfRange ? (RANDOM.nextBoolean() ? 32 : 52) : (36 + RANDOM.nextDouble() * 14);
        exam.getResults().put("hemoglobin", round2(hgb));
        exam.getResults().put("hematocrit", round2(hct));
        Map<String, Object> ref = new HashMap<>();
        ref.put("hemoglobin", "12-17 g/dL");
        ref.put("hematocrit", "36-50%");
        exam.setReferenceValues(ref);
        exam.setStatus(evaluateHemogram(hgb, hct));
    }

    private void fillGlucose(LabExam exam, boolean outOfRange) {
        double g = outOfRange ? (RANDOM.nextBoolean() ? 55 : 140) : (70 + RANDOM.nextDouble() * 30);
        exam.getResults().put("glucose", round2(g));
        Map<String, Object> ref = new HashMap<>();
        ref.put("glucose", "70-100 mg/dL");
        exam.setReferenceValues(ref);
        exam.setStatus(g >= 70 && g <= 100 ? "normal" : "abnormal");
    }

    private void fillLipidProfile(LabExam exam, boolean outOfRange) {
        double chol = outOfRange ? 220 + RANDOM.nextDouble() * 40 : 150 + RANDOM.nextDouble() * 40;
        double hdl = outOfRange ? 30 + RANDOM.nextDouble() * 8 : 45 + RANDOM.nextDouble() * 20;
        double tg = outOfRange ? 180 + RANDOM.nextDouble() * 60 : 80 + RANDOM.nextDouble() * 50;
        exam.getResults().put("totalCholesterol", round2(chol));
        exam.getResults().put("hdl", round2(hdl));
        exam.getResults().put("triglycerides", round2(tg));
        Map<String, Object> ref = new HashMap<>();
        ref.put("totalCholesterol", "<200");
        ref.put("hdl", ">40");
        ref.put("triglycerides", "<150");
        exam.setReferenceValues(ref);
        boolean ok = chol < 200 && hdl > 40 && tg < 150;
        exam.setStatus(ok ? "normal" : "abnormal");
    }

    private String evaluateHemogram(double hgb, double hct) {
        boolean ok = hgb >= 12 && hgb <= 17 && hct >= 36 && hct <= 50;
        return ok ? "normal" : "abnormal";
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public List<LabExam> getExamsByPatient(UUID patientId) {
        List<LabExam> list = new ArrayList<>();
        for (LabExam e : dataStore.getLabExams().values()) {
            if (patientId.equals(e.getPatientId())) {
                list.add(e);
            }
        }
        return list;
    }
}
