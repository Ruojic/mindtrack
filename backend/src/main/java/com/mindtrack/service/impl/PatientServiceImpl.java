package com.mindtrack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindtrack.dto.PatientRequest;
import com.mindtrack.entity.Patient;
import com.mindtrack.mapper.PatientMapper;
import com.mindtrack.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements PatientService {
    
    @Override
    public List<Patient> listByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Patient>()
                .eq(Patient::getUserId, userId)
                .orderByDesc(Patient::getCreatedAt));
    }
    
    @Override
    public Patient create(Long userId, PatientRequest request) {
        Patient patient = new Patient();
        patient.setUserId(userId);
        patient.setName(request.getName());
        patient.setDiagnosis(request.getDiagnosis());
        patient.setGender(request.getGender());
        patient.setBirthDate(request.getBirthDate());
        patient.setNotes(request.getNotes());
        
        save(patient);
        return patient;
    }
    
    @Override
    public Patient update(Long id, PatientRequest request) {
        Patient patient = getById(id);
        if (patient == null) {
            throw new RuntimeException("患者不存在");
        }
        
        patient.setName(request.getName());
        patient.setDiagnosis(request.getDiagnosis());
        patient.setGender(request.getGender());
        patient.setBirthDate(request.getBirthDate());
        patient.setNotes(request.getNotes());
        
        updateById(patient);
        return patient;
    }
    
    @Override
    public void deleteByUserId(Long userId, Long patientId) {
        Patient patient = getById(patientId);
        if (patient == null || !patient.getUserId().equals(userId)) {
            throw new RuntimeException("患者不存在或无权删除");
        }
        
        removeById(patientId);
    }
}
