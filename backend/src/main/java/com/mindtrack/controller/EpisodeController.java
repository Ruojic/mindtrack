package com.mindtrack.controller;

import com.mindtrack.common.Result;
import com.mindtrack.dto.EpisodeRequest;
import com.mindtrack.service.EpisodeService;
import com.mindtrack.vo.AnalysisResponse;
import com.mindtrack.vo.EpisodeResponse;
import com.mindtrack.vo.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients/{patientId}/episodes")
@RequiredArgsConstructor
public class EpisodeController {
    
    private final EpisodeService episodeService;
    
    @PostMapping
    public Result<EpisodeResponse> create(
            @PathVariable Long patientId,
            @RequestBody EpisodeRequest request) {
        EpisodeResponse response = episodeService.create(patientId, request);
        return Result.success(response);
    }
    
    @GetMapping
    public Result<PageResponse<EpisodeResponse>> list(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        PageResponse<EpisodeResponse> response = episodeService.listByPatientId(patientId, page, size, startDate, endDate);
        return Result.success(response);
    }
    
    @GetMapping("/{id}")
    public Result<EpisodeResponse> get(
            @PathVariable Long patientId,
            @PathVariable Long id) {
        EpisodeResponse response = episodeService.getById(patientId, id);
        return Result.success(response);
    }
    
    @PutMapping("/{id}")
    public Result<EpisodeResponse> update(
            @PathVariable Long patientId,
            @PathVariable Long id,
            @RequestBody EpisodeRequest request) {
        EpisodeResponse response = episodeService.update(patientId, id, request);
        return Result.success(response);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @PathVariable Long patientId,
            @PathVariable Long id) {
        episodeService.delete(patientId, id);
        return Result.success();
    }
    
    @GetMapping("/analysis")
    public Result<AnalysisResponse> getAnalysis(
            @PathVariable Long patientId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        AnalysisResponse response = episodeService.getAnalysis(patientId, startDate, endDate);
        return Result.success(response);
    }
}
