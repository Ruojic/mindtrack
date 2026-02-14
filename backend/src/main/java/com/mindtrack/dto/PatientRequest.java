package com.mindtrack.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PatientRequest {
    private String name;
    private String diagnosis;
    private Integer gender;
    private LocalDate birthDate;
    private String notes;
}
