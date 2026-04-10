package com.clinica.controller;

import com.clinica.dto.CompleteHistoryDTO;
import com.clinica.dto.LabExamRequest;
import com.clinica.dto.PrescriptionRequest;
import com.clinica.dto.RegisterPatientRequest;
import com.clinica.dto.ScheduleAppointmentRequest;
import com.clinica.facade.ClinicFacade;
import com.clinica.model.Appointment;
import com.clinica.model.Doctor;
import com.clinica.model.LabExam;
import com.clinica.model.Patient;
import com.clinica.model.Prescription;
import com.clinica.service.AgendaService;
import com.clinica.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API REST del sistema clínico (rutas alineadas al README del proyecto).
 */
@RestController
@RequestMapping("/api/clinica")
public class ClinicController {

    private final PatientService patientService;
    private final AgendaService agendaService;
    private final ClinicFacade clinicFacade;

    public ClinicController(PatientService patientService, AgendaService agendaService, ClinicFacade clinicFacade) {
        this.patientService = patientService;
        this.agendaService = agendaService;
        this.clinicFacade = clinicFacade;
    }

    @PostMapping("/paciente")
    public ResponseEntity<Patient> registerPatient(@Valid @RequestBody RegisterPatientRequest req) {
        Patient p = new Patient();
        p.setFirstName(req.getFirstName());
        p.setLastName(req.getLastName());
        p.setDocument(req.getDocument());
        p.setEmail(req.getEmail());
        p.setPassword(req.getPassword());
        if (req.getAllergies() != null) {
            p.setAllergies(req.getAllergies());
        }
        Patient created = patientService.register(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/cita")
    public ResponseEntity<Appointment> schedule(@Valid @RequestBody ScheduleAppointmentRequest req) {
        Appointment a = clinicFacade.scheduleAppointment(req.getPatientId(), req.getSpecialty(), req.getDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(a);
    }

    @GetMapping("/historia/{pacienteId}")
    public ResponseEntity<CompleteHistoryDTO> history(@PathVariable("pacienteId") UUID patientId) {
        CompleteHistoryDTO dto = clinicFacade.getCompleteHistory(patientId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/prescripcion")
    public ResponseEntity<Prescription> prescription(@Valid @RequestBody PrescriptionRequest req) {
        Prescription p = clinicFacade.generatePrescription(req.getPatientId(), req.getDoctorId(), req.getMedications());
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }

    @PostMapping("/laboratorio")
    public ResponseEntity<List<LabExam>> lab(@Valid @RequestBody LabExamRequest req) {
        List<LabExam> exams = clinicFacade.requestLabExams(req.getPatientId(), req.getExamTypes());
        return ResponseEntity.status(HttpStatus.CREATED).body(exams);
    }

    @GetMapping("/medicos")
    public ResponseEntity<List<Doctor>> doctors(@RequestParam(value = "especialidad", required = false) String specialty) {
        List<Doctor> list = agendaService.getDoctorsBySpecialty(specialty != null ? specialty : "");
        return ResponseEntity.ok(list);
    }
}
