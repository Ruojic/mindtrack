package com.mindtrack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindtrack.dto.PatientRequest;
import com.mindtrack.entity.Patient;
import java.util.List;

public interface PatientService extends IService<Patient> {
    
    List<Patient> listByUserId(Long userId);
    
    Patient create(Long userId, PatientRequest request);
    
    Patient update(Long id, PatientRequest request);
    
    void deleteByUserId(Long userId, Long patientId);
}
