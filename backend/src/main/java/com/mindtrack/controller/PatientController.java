package com.mindtrack.controller;

import com.mindtrack.common.Result;
import com.mindtrack.dto.PatientRequest;
import com.mindtrack.entity.Patient;
import com.mindtrack.service.PatientService;
import com.mindtrack.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {
    
    private final PatientService patientService;
    private final JwtUtil jwtUtil;
    
    @GetMapping
    public Result<List<Patient>> list(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        List<Patient> patients = patientService.listByUserId(userId);
        return Result.success(patients);
    }
    
    @PostMapping
    public Result<Patient> create(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody PatientRequest request) {
        Long userId = getUserIdFromToken(token);
        Patient patient = patientService.create(userId, request);
        return Result.success(patient);
    }
    
    @PutMapping("/{id}")
    public Result<Patient> update(
            @PathVariable Long id,
            @RequestBody PatientRequest request) {
        Patient patient = patientService.update(id, request);
        return Result.success(patient);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        patientService.deleteByUserId(userId, id);
        return Result.success();
    }
    
    private Long getUserIdFromToken(String token) {
        if (token == null || token.isEmpty()) {
            return 1L;
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserId(token);
    }
}
