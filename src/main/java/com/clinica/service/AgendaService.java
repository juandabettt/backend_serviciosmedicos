package com.clinica.service;

import com.clinica.model.Appointment;
import com.clinica.model.AppointmentStatus;
import com.clinica.model.Doctor;
import com.clinica.util.DataStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Disponibilidad de médicos, reserva de turnos y cancelación de citas.
 */
@Service
public class AgendaService {

    private final DataStore dataStore;

    public AgendaService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Doctor> getDoctorsBySpecialty(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return new ArrayList<>(dataStore.getDoctors().values());
        }
        String want = specialty.trim();
        List<Doctor> out = new ArrayList<>();
        for (Doctor d : dataStore.getDoctors().values()) {
            if (d.getSpecialty() != null && d.getSpecialty().equalsIgnoreCase(want)) {
                out.add(d);
            }
        }
        return out;
    }

    public List<String> getAvailability(UUID doctorId) {
        Doctor d = dataStore.getDoctors().get(doctorId);
        if (d == null) {
            throw new RuntimeException("Doctor not found");
        }
        return new ArrayList<>(d.getAvailableSlots());
    }

    /**
     * Quita el slot, crea la cita y la persiste; actualiza la lista de citas del paciente.
     */
    public Appointment reserveSlot(UUID doctorId, UUID patientId, String isoDateTime, String specialty) {
        Doctor doctor = dataStore.getDoctors().get(doctorId);
        if (doctor == null) {
            throw new RuntimeException("Doctor not found");
        }
        List<String> slots = doctor.getAvailableSlots();
        int idx = -1;
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i) != null && slots.get(i).equals(isoDateTime)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) {
            throw new IllegalStateException("Slot no longer available");
        }
        slots.remove(idx);

        Appointment a = new Appointment();
        a.setId(UUID.randomUUID());
        a.setPatientId(patientId);
        a.setDoctorId(doctorId);
        a.setSpecialty(specialty != null ? specialty : doctor.getSpecialty());
        a.setDateTime(isoDateTime);
        a.setStatus(AppointmentStatus.PENDING);
        a.setReminder("");
        dataStore.getAppointments().put(a.getId(), a);

        var patient = dataStore.getPatients().get(patientId);
        if (patient != null) {
            patient.getAppointmentIds().add(a.getId());
        }
        return a;
    }

    public Appointment cancelAppointment(UUID appointmentId) {
        Appointment a = dataStore.getAppointments().get(appointmentId);
        if (a == null) {
            throw new RuntimeException("Appointment not found");
        }
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            return a;
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        Doctor doctor = dataStore.getDoctors().get(a.getDoctorId());
        if (doctor != null && a.getDateTime() != null) {
            doctor.getAvailableSlots().add(a.getDateTime());
        }
        return a;
    }
}
