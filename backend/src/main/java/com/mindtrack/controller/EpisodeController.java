package com.mindtrack.controller;

import com.mindtrack.common.Result;
import com.mindtrack.dto.EpisodeRequest;
import com.mindtrack.entity.Episode;
import com.mindtrack.service.EpisodeService;
import com.mindtrack.vo.AnalysisResponse;
import com.mindtrack.vo.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients/{patientId}/episodes")
@RequiredArgsConstructor
public class EpisodeController {
    
    private final EpisodeService episodeService;
    
    @PostMapping
    public Result<Episode> create(
            @PathVariable Long patientId,
            @RequestBody EpisodeRequest request) {
        Episode episode = episodeService.create(patientId, request);
        return Result.success(episode);
    }
    
    @GetMapping
    public Result<PageResponse<Episode>> list(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        PageResponse<Episode> response = episodeService.listByPatientId(patientId, page, size, startDate, endDate);
        return Result.success(response);
    }
    
    @GetMapping("/{id}")
    public Result<Episode> get(
            @PathVariable Long patientId,
            @PathVariable Long id) {
        Episode episode = episodeService.getById(id);
        return Result.success(episode);
    }
    
    @PutMapping("/{id}")
    public Result<Episode> update(
            @PathVariable Long patientId,
            @PathVariable Long id,
            @RequestBody EpisodeRequest request) {
        Episode episode = episodeService.update(patientId, id, request);
        return Result.success(episode);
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
