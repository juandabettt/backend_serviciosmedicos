package com.clinica.util;

import com.clinica.model.Appointment;
import com.clinica.model.ClinicalHistory;
import com.clinica.model.Doctor;
import com.clinica.model.LabExam;
import com.clinica.model.Patient;
import com.clinica.model.Prescription;
import com.clinica.model.PrescriptionMedication;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Almacén en memoria (singleton por contenedor Spring) con datos precargados para pruebas.
 */
@Component
public class DataStore {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /** IDs fijos para documentación y pruebas manuales */
    public static final UUID SEED_PATIENT_1_ID = UUID.fromString("a0000001-0000-4000-8000-000000000001");
    public static final UUID SEED_PATIENT_2_ID = UUID.fromString("a0000001-0000-4000-8000-000000000002");

    public static final UUID SEED_DOCTOR_ANA_ID = UUID.fromString("d0000001-0000-4000-8000-000000000001");
    public static final UUID SEED_DOCTOR_LUIS_ID = UUID.fromString("d0000001-0000-4000-8000-000000000002");

    private final Map<UUID, Patient> patients = new HashMap<>();
    private final Map<UUID, Doctor> doctors = new HashMap<>();
    private final Map<UUID, Appointment> appointments = new HashMap<>();
    private final Map<UUID, ClinicalHistory> clinicalHistories = new HashMap<>();
    private final Map<UUID, Prescription> prescriptions = new HashMap<>();
    private final Map<UUID, LabExam> labExams = new HashMap<>();

    public Map<UUID, Patient> getPatients() {
        return patients;
    }

    public Map<UUID, Doctor> getDoctors() {
        return doctors;
    }

    public Map<UUID, Appointment> getAppointments() {
        return appointments;
    }

    public Map<UUID, ClinicalHistory> getClinicalHistories() {
        return clinicalHistories;
    }

    public Map<UUID, Prescription> getPrescriptions() {
        return prescriptions;
    }

    public Map<UUID, LabExam> getLabExams() {
        return labExams;
    }

    @PostConstruct
    void seed() {
        seedDoctors();
        seedPatientsAndRelated();
    }

    private void seedDoctors() {
        LocalDateTime base = LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0);

        Doctor ana = new Doctor();
        ana.setId(UUID.fromString("d0000001-0000-4000-8000-000000000001"));
        ana.setName("Dra. Ana Torres");
        ana.setSpecialty("Cardiology");
        ana.setAvailableSlots(futureSlots(base, 6));

        Doctor luis = new Doctor();
        luis.setId(UUID.fromString("d0000001-0000-4000-8000-000000000002"));
        luis.setName("Dr. Luis Pérez");
        luis.setSpecialty("Cardiology");
        luis.setAvailableSlots(futureSlots(base.plusHours(1), 6));

        Doctor maria = new Doctor();
        maria.setId(UUID.fromString("d0000001-0000-4000-8000-000000000003"));
        maria.setName("Dra. María Gómez");
        maria.setSpecialty("Pediatrics");
        maria.setAvailableSlots(futureSlots(base.plusHours(2), 6));

        Doctor carlos = new Doctor();
        carlos.setId(UUID.fromString("d0000001-0000-4000-8000-000000000004"));
        carlos.setName("Dr. Carlos Ruiz");
        carlos.setSpecialty("General Medicine");
        carlos.setAvailableSlots(futureSlots(base.plusHours(3), 6));

        Doctor sofia = new Doctor();
        sofia.setId(UUID.fromString("d0000001-0000-4000-8000-000000000005"));
        sofia.setName("Dra. Sofía Castro");
        sofia.setSpecialty("Neurology");
        sofia.setAvailableSlots(futureSlots(base.plusHours(4), 6));

        doctors.put(ana.getId(), ana);
        doctors.put(luis.getId(), luis);
        doctors.put(maria.getId(), maria);
        doctors.put(carlos.getId(), carlos);
        doctors.put(sofia.getId(), sofia);
    }

    private static List<String> futureSlots(LocalDateTime start, int count) {
        List<String> slots = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            slots.add(start.plusHours(i * 2L).format(ISO));
        }
        return slots;
    }

    private void seedPatientsAndRelated() {
        Patient p1 = new Patient();
        p1.setId(SEED_PATIENT_1_ID);
        p1.setFirstName("John");
        p1.setLastName("SeedOne");
        p1.setDocument("DOC-SEED-001");
        p1.setEmail("john.seed1@example.com");
        p1.setPassword("changeme");
        p1.getAllergies().add("Penicillin");

        Patient p2 = new Patient();
        p2.setId(SEED_PATIENT_2_ID);
        p2.setFirstName("Jane");
        p2.setLastName("SeedTwo");
        p2.setDocument("DOC-SEED-002");
        p2.setEmail("jane.seed2@example.com");
        p2.setPassword("changeme");
        p2.getAllergies().add("Ibuprofen");

        patients.put(p1.getId(), p1);
        patients.put(p2.getId(), p2);

        ClinicalHistory h1 = new ClinicalHistory();
        h1.setId(UUID.fromString("f0000001-0000-4000-8000-000000000001"));
        h1.setPatientId(p1.getId());
        h1.getAllergies().add("Penicillin");
        ClinicalHistory.Consultation c1 = new ClinicalHistory.Consultation();
        c1.setDate(LocalDateTime.now().minusDays(5).format(ISO));
        c1.setDiagnosis("Hypertension follow-up");
        c1.setDoctorName("Dra. Ana Torres");
        c1.setNotes("Blood pressure stable.");
        h1.getConsultations().add(c1);

        ClinicalHistory h2 = new ClinicalHistory();
        h2.setId(UUID.fromString("f0000001-0000-4000-8000-000000000002"));
        h2.setPatientId(p2.getId());
        h2.getAllergies().add("Ibuprofen");
        ClinicalHistory.Consultation c2 = new ClinicalHistory.Consultation();
        c2.setDate(LocalDateTime.now().minusDays(3).format(ISO));
        c2.setDiagnosis("Migraine");
        c2.setDoctorName("Dra. Sofía Castro");
        c2.setNotes("Prescribed rest and hydration.");
        h2.getConsultations().add(c2);

        clinicalHistories.put(h1.getId(), h1);
        clinicalHistories.put(h2.getId(), h2);

        Prescription pr1 = new Prescription();
        pr1.setId(UUID.fromString("c0000001-0000-4000-8000-000000000001"));
        pr1.setPatientId(p1.getId());
        pr1.setDoctorId(SEED_DOCTOR_ANA_ID);
        pr1.setDate(LocalDateTime.now().minusDays(2).format(ISO));
        PrescriptionMedication m1 = new PrescriptionMedication();
        m1.setName("Losartan");
        m1.setDose("50mg");
        m1.setDuration("30 days");
        pr1.getMedications().add(m1);

        Prescription pr2 = new Prescription();
        pr2.setId(UUID.fromString("c0000001-0000-4000-8000-000000000002"));
        pr2.setPatientId(p2.getId());
        pr2.setDoctorId(UUID.fromString("d0000001-0000-4000-8000-000000000005"));
        pr2.setDate(LocalDateTime.now().minusDays(1).format(ISO));
        PrescriptionMedication m2 = new PrescriptionMedication();
        m2.setName("Sumatriptan");
        m2.setDose("50mg");
        m2.setDuration("10 days");
        pr2.getMedications().add(m2);

        prescriptions.put(pr1.getId(), pr1);
        prescriptions.put(pr2.getId(), pr2);

        LabExam e1 = new LabExam();
        e1.setId(UUID.fromString("e0000001-0000-4000-8000-000000000001"));
        e1.setPatientId(p1.getId());
        e1.setType("hemogram");
        e1.getResults().put("hemoglobin", 14.2);
        e1.getResults().put("hematocrit", 42.0);
        e1.getReferenceValues().put("hemoglobin", "12-17 g/dL");
        e1.getReferenceValues().put("hematocrit", "36-50%");
        e1.setStatus("normal");
        e1.setDate(LocalDateTime.now().minusDays(4).format(ISO));

        LabExam e2 = new LabExam();
        e2.setId(UUID.fromString("e0000001-0000-4000-8000-000000000002"));
        e2.setPatientId(p2.getId());
        e2.setType("glucose");
        e2.getResults().put("glucose", 88.0);
        e2.getReferenceValues().put("glucose", "70-100 mg/dL");
        e2.setStatus("normal");
        e2.setDate(LocalDateTime.now().minusDays(2).format(ISO));

        labExams.put(e1.getId(), e1);
        labExams.put(e2.getId(), e2);
    }
}
