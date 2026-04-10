package com.clinica.dto;

import com.clinica.model.ClinicalHistory;
import com.clinica.model.LabExam;
import com.clinica.model.Prescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompleteHistoryDTO {

    private ClinicalHistory clinicalHistory;
    private List<Prescription> prescriptions;
    private List<LabExam> exams;
}
