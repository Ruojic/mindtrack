package com.mindtrack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindtrack.dto.EpisodeRequest;
import com.mindtrack.entity.Episode;
import com.mindtrack.mapper.EpisodeMapper;
import com.mindtrack.service.EpisodeService;
import com.mindtrack.vo.AnalysisResponse;
import com.mindtrack.vo.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EpisodeServiceImpl extends ServiceImpl<EpisodeMapper, Episode> implements EpisodeService {
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public Episode create(Long patientId, EpisodeRequest request) {
        Episode episode = new Episode();
        episode.setPatientId(patientId);
        episode.setRecorderType(request.getRecorderType());
        episode.setEpisodeTime(LocalDateTime.parse(request.getEpisodeTime(), DATE_TIME_FORMATTER));
        episode.setIntensity(request.getIntensity());
        episode.setDuration(request.getDuration());
        episode.setTriggers(request.getTriggers());
        episode.setEmotionTypes(request.getEmotionTypes());
        episode.setBehaviors(request.getBehaviors());
        episode.setDescription(request.getDescription());
        
        save(episode);
        return episode;
    }
    
    @Override
    public Episode update(Long patientId, Long episodeId, EpisodeRequest request) {
        Episode episode = getById(episodeId);
        if (episode == null || !episode.getPatientId().equals(patientId)) {
            throw new RuntimeException("记录不存在");
        }
        
        episode.setRecorderType(request.getRecorderType());
        episode.setEpisodeTime(LocalDateTime.parse(request.getEpisodeTime(), DATE_TIME_FORMATTER));
        episode.setIntensity(request.getIntensity());
        episode.setDuration(request.getDuration());
        episode.setTriggers(request.getTriggers());
        episode.setEmotionTypes(request.getEmotionTypes());
        episode.setBehaviors(request.getBehaviors());
        episode.setDescription(request.getDescription());
        
        updateById(episode);
        return episode;
    }
    
    @Override
    public void delete(Long patientId, Long episodeId) {
        Episode episode = getById(episodeId);
        if (episode == null || !episode.getPatientId().equals(patientId)) {
            throw new RuntimeException("记录不存在");
        }
        
        removeById(episodeId);
    }
    
    @Override
    public PageResponse<Episode> listByPatientId(Long patientId, Integer page, Integer size, String startDate, String endDate) {
        LambdaQueryWrapper<Episode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Episode::getPatientId, patientId);
        
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Episode::getEpisodeTime, LocalDateTime.parse(startDate + " 00:00:00", DATE_TIME_FORMATTER));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Episode::getEpisodeTime, LocalDateTime.parse(endDate + " 23:59:59", DATE_TIME_FORMATTER));
        }
        
        wrapper.orderByDesc(Episode::getEpisodeTime);
        
        Page<Episode> pageResult = page(new Page<>(page, size), wrapper);
        
        return PageResponse.of(pageResult.getTotal(), page, size, pageResult.getRecords());
    }
    
    @Override
    public AnalysisResponse getAnalysis(Long patientId, String startDate, String endDate) {
        LambdaQueryWrapper<Episode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Episode::getPatientId, patientId);
        
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Episode::getEpisodeTime, LocalDateTime.parse(startDate + " 00:00:00", DATE_TIME_FORMATTER));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Episode::getEpisodeTime, LocalDateTime.parse(endDate + " 23:59:59", DATE_TIME_FORMATTER));
        }
        
        List<Episode> episodes = list(wrapper);
        
        AnalysisResponse response = new AnalysisResponse();
        response.setTotalEpisodes((long) episodes.size());
        
        if (episodes.isEmpty()) {
            response.setAvgIntensity(0.0);
            response.setHourlyDistribution(new ArrayList<>());
            response.setTriggerStats(new ArrayList<>());
            response.setEmotionStats(new ArrayList<>());
            response.setBehaviorStats(new ArrayList<>());
            response.setIntensityDistribution(new ArrayList<>());
            return response;
        }
        
        double avgIntensity = episodes.stream()
                .mapToInt(Episode::getIntensity)
                .average()
                .orElse(0.0);
        response.setAvgIntensity(Math.round(avgIntensity * 100.0) / 100.0);
        
        response.setHourlyDistribution(calculateHourlyDistribution(episodes));
        response.setTriggerStats(calculateStats(episodes, Episode::getTriggers));
        response.setEmotionStats(calculateStats(episodes, Episode::getEmotionTypes));
        response.setBehaviorStats(calculateStats(episodes, Episode::getBehaviors));
        response.setIntensityDistribution(calculateIntensityDistribution(episodes));
        
        return response;
    }
    
    private List<AnalysisResponse.StatItem> calculateHourlyDistribution(List<Episode> episodes) {
        Map<Integer, Integer> hourCount = new HashMap<>();
        for (int i = 0; i < 24; i++) {
            hourCount.put(i, 0);
        }
        
        for (Episode episode : episodes) {
            int hour = episode.getEpisodeTime().getHour();
            hourCount.put(hour, hourCount.get(hour) + 1);
        }
        
        int total = episodes.size();
        List<AnalysisResponse.StatItem> result = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            int count = hourCount.get(i);
            double percentage = Math.round(count * 1000.0 / total) / 10.0;
            result.add(new AnalysisResponse.StatItem(String.valueOf(i), count, percentage));
        }
        
        return result;
    }
    
    private List<AnalysisResponse.StatItem> calculateStats(List<Episode> episodes, 
            java.util.function.Function<Episode, List<String>> getter) {
        Map<String, Integer> countMap = new HashMap<>();
        int totalItems = 0;
        
        for (Episode episode : episodes) {
            List<String> items = getter.apply(episode);
            if (items != null) {
                for (String item : items) {
                    countMap.put(item, countMap.getOrDefault(item, 0) + 1);
                    totalItems++;
                }
            }
        }
        
        if (totalItems == 0) {
            return new ArrayList<>();
        }
        
        final int finalTotalItems = totalItems;
        return countMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(10)
                .map(entry -> {
                    double percentage = Math.round(entry.getValue() * 1000.0 / finalTotalItems) / 10.0;
                    return new AnalysisResponse.StatItem(entry.getKey(), entry.getValue(), percentage);
                })
                .collect(Collectors.toList());
    }
    
    private List<AnalysisResponse.StatItem> calculateIntensityDistribution(List<Episode> episodes) {
        Map<Integer, Integer> intensityCount = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            intensityCount.put(i, 0);
        }
        
        for (Episode episode : episodes) {
            int intensity = episode.getIntensity();
            intensityCount.put(intensity, intensityCount.get(intensity) + 1);
        }
        
        int total = episodes.size();
        List<AnalysisResponse.StatItem> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int count = intensityCount.get(i);
            double percentage = Math.round(count * 1000.0 / total) / 10.0;
            result.add(new AnalysisResponse.StatItem(String.valueOf(i), count, percentage));
        }
        
        return result;
    }
}
