package com.clinica.facade;

import com.clinica.dto.CompleteHistoryDTO;
import com.clinica.model.Appointment;
import com.clinica.model.Doctor;
import com.clinica.model.LabExam;
import com.clinica.model.Prescription;
import com.clinica.model.PrescriptionMedication;
import com.clinica.service.AgendaService;
import com.clinica.service.ClinicalHistoryService;
import com.clinica.service.LaboratoryService;
import com.clinica.service.PatientService;
import com.clinica.service.PrescriptionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Orquestador que combina varios subsistemas por caso de uso (patrón Facade).
 */
@Service
public class ClinicFacade {

    private final PatientService patientService;
    private final AgendaService agendaService;
    private final ClinicalHistoryService clinicalHistoryService;
    private final PrescriptionService prescriptionService;
    private final LaboratoryService laboratoryService;

    public ClinicFacade(PatientService patientService,
                        AgendaService agendaService,
                        ClinicalHistoryService clinicalHistoryService,
                        PrescriptionService prescriptionService,
                        LaboratoryService laboratoryService) {
        this.patientService = patientService;
        this.agendaService = agendaService;
        this.clinicalHistoryService = clinicalHistoryService;
        this.prescriptionService = prescriptionService;
        this.laboratoryService = laboratoryService;
    }

    public Appointment scheduleAppointment(UUID patientId, String specialty, String isoDateTime) {
        patientService.findById(patientId);
        List<Doctor> doctors = agendaService.getDoctorsBySpecialty(specialty);
        Doctor chosen = null;
        for (Doctor d : doctors) {
            if (d.getAvailableSlots() != null && d.getAvailableSlots().contains(isoDateTime)) {
                chosen = d;
                break;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("No doctor with an available slot for this specialty and date");
        }
        return agendaService.reserveSlot(chosen.getId(), patientId, isoDateTime, specialty);
    }

    public CompleteHistoryDTO getCompleteHistory(UUID patientId) {
        patientService.findById(patientId);
        var history = clinicalHistoryService.getHistory(patientId);
        var prescriptions = prescriptionService.getByPatient(patientId);
        var exams = laboratoryService.getExamsByPatient(patientId);
        return new CompleteHistoryDTO(history, prescriptions, exams);
    }

    public Prescription generatePrescription(UUID patientId, UUID doctorId, List<PrescriptionMedication> medications) {
        List<String> names = medications.stream()
                .map(PrescriptionMedication::getName)
                .collect(Collectors.toList());
        List<String> conflicts = patientService.validateAllergies(patientId, names);
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Allergy conflict for medications: " + String.join(", ", conflicts));
        }
        Prescription p = new Prescription();
        p.setPatientId(patientId);
        p.setDoctorId(doctorId);
        p.setMedications(new ArrayList<>(medications));
        return prescriptionService.create(p);
    }

    public List<LabExam> requestLabExams(UUID patientId, List<String> examTypes) {
        patientService.findById(patientId);
        List<LabExam> results = new ArrayList<>();
        for (String t : examTypes) {
            results.add(laboratoryService.requestExam(patientId, t));
        }
        return results;
    }
}
