package com.mindtrack.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mindtrack.dto.EpisodeRequest;
import com.mindtrack.entity.Episode;
import com.mindtrack.vo.AnalysisResponse;
import com.mindtrack.vo.EpisodeResponse;
import com.mindtrack.vo.PageResponse;

public interface EpisodeService extends IService<Episode> {
    
    EpisodeResponse create(Long patientId, EpisodeRequest request);
    
    EpisodeResponse update(Long patientId, Long episodeId, EpisodeRequest request);
    
    void delete(Long patientId, Long episodeId);
    
    EpisodeResponse getById(Long patientId, Long episodeId);
    
    PageResponse<EpisodeResponse> listByPatientId(Long patientId, Integer page, Integer size, String startDate, String endDate);
    
    AnalysisResponse getAnalysis(Long patientId, String startDate, String endDate);
}
