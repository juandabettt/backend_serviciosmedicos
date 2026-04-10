package com.clinica.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class Patient {

    private UUID id;
    private String firstName;
    private String lastName;
    /** Documento único (DNI, etc.) */
    private String document;
    private String email;
    private String password;
    private List<String> allergies = new ArrayList<>();
    private List<UUID> appointmentIds = new ArrayList<>();
}
