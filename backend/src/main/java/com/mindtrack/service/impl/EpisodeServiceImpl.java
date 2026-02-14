package com.mindtrack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindtrack.dto.EpisodeRequest;
import com.mindtrack.entity.Episode;
import com.mindtrack.entity.EpisodeTag;
import com.mindtrack.entity.Tag;
import com.mindtrack.exception.BusinessException;
import com.mindtrack.mapper.EpisodeMapper;
import com.mindtrack.mapper.EpisodeTagMapper;
import com.mindtrack.mapper.TagMapper;
import com.mindtrack.service.EpisodeService;
import com.mindtrack.vo.AnalysisResponse;
import com.mindtrack.vo.EpisodeResponse;
import com.mindtrack.vo.PageResponse;
import com.mindtrack.vo.TagInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EpisodeServiceImpl extends ServiceImpl<EpisodeMapper, Episode> implements EpisodeService {
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final TagMapper tagMapper;
    private final EpisodeTagMapper episodeTagMapper;
    
    @Override
    @Transactional
    public EpisodeResponse create(Long patientId, EpisodeRequest request) {
        Episode episode = new Episode();
        episode.setPatientId(patientId);
        episode.setRecorderType(request.getRecorderType());
        episode.setEpisodeTime(LocalDateTime.parse(request.getEpisodeTime(), DATE_TIME_FORMATTER));
        episode.setIntensity(request.getIntensity());
        episode.setDuration(request.getDuration());
        episode.setDescription(request.getDescription());
        
        save(episode);
        
        saveEpisodeTags(episode.getId(), request.getTriggerIds(), request.getEmotionIds(), request.getBehaviorIds());
        
        return buildEpisodeResponse(episode);
    }
    
    @Override
    @Transactional
    public EpisodeResponse update(Long patientId, Long episodeId, EpisodeRequest request) {
        Episode episode = getById(episodeId);
        if (episode == null || !episode.getPatientId().equals(patientId)) {
            throw new BusinessException("记录不存在");
        }
        
        episode.setRecorderType(request.getRecorderType());
        episode.setEpisodeTime(LocalDateTime.parse(request.getEpisodeTime(), DATE_TIME_FORMATTER));
        episode.setIntensity(request.getIntensity());
        episode.setDuration(request.getDuration());
        episode.setDescription(request.getDescription());
        
        updateById(episode);
        
        episodeTagMapper.deleteByEpisodeId(episodeId);
        saveEpisodeTags(episodeId, request.getTriggerIds(), request.getEmotionIds(), request.getBehaviorIds());
        
        return buildEpisodeResponse(episode);
    }
    
    @Override
    @Transactional
    public void delete(Long patientId, Long episodeId) {
        Episode episode = getById(episodeId);
        if (episode == null || !episode.getPatientId().equals(patientId)) {
            throw new BusinessException("记录不存在");
        }
        
        episodeTagMapper.deleteByEpisodeId(episodeId);
        removeById(episodeId);
    }
    
    @Override
    public EpisodeResponse getById(Long patientId, Long episodeId) {
        Episode episode = super.getById(episodeId);
        if (episode == null || !episode.getPatientId().equals(patientId)) {
            throw new BusinessException("记录不存在");
        }
        return buildEpisodeResponse(episode);
    }
    
    @Override
    public PageResponse<EpisodeResponse> listByPatientId(Long patientId, Integer page, Integer size, String startDate, String endDate) {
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
        
        List<EpisodeResponse> responses = pageResult.getRecords().stream()
            .map(this::buildEpisodeResponse)
            .collect(Collectors.toList());
        
        return PageResponse.of(pageResult.getTotal(), page, size, responses);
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
        response.setTriggerStats(calculateTagStats(episodes, "TRIGGER"));
        response.setEmotionStats(calculateTagStats(episodes, "EMOTION"));
        response.setBehaviorStats(calculateTagStats(episodes, "BEHAVIOR"));
        response.setIntensityDistribution(calculateIntensityDistribution(episodes));
        
        return response;
    }
    
    private void saveEpisodeTags(Long episodeId, List<Long> triggerIds, List<Long> emotionIds, List<Long> behaviorIds) {
        List<Long> allTagIds = new ArrayList<>();
        if (triggerIds != null) allTagIds.addAll(triggerIds);
        if (emotionIds != null) allTagIds.addAll(emotionIds);
        if (behaviorIds != null) allTagIds.addAll(behaviorIds);
        
        for (Long tagId : allTagIds) {
            EpisodeTag episodeTag = new EpisodeTag();
            episodeTag.setEpisodeId(episodeId);
            episodeTag.setTagId(tagId);
            episodeTagMapper.insert(episodeTag);
        }
    }
    
    private EpisodeResponse buildEpisodeResponse(Episode episode) {
        List<Long> tagIds = episodeTagMapper.findTagIdsByEpisodeId(episode.getId());
        
        Map<String, List<TagInfo>> tagsByType = new HashMap<>();
        tagsByType.put("TRIGGER", new ArrayList<>());
        tagsByType.put("EMOTION", new ArrayList<>());
        tagsByType.put("BEHAVIOR", new ArrayList<>());
        
        for (Long tagId : tagIds) {
            Tag tag = tagMapper.selectById(tagId);
            if (tag != null) {
                TagInfo tagInfo = new TagInfo(tag.getId(), tag.getName());
                tagsByType.get(tag.getType()).add(tagInfo);
            }
        }
        
        return EpisodeResponse.builder()
            .id(episode.getId())
            .patientId(episode.getPatientId())
            .recorderType(episode.getRecorderType())
            .episodeTime(episode.getEpisodeTime())
            .intensity(episode.getIntensity())
            .duration(episode.getDuration())
            .triggers(tagsByType.get("TRIGGER"))
            .emotions(tagsByType.get("EMOTION"))
            .behaviors(tagsByType.get("BEHAVIOR"))
            .description(episode.getDescription())
            .createTime(episode.getCreateTime())
            .updateTime(episode.getUpdateTime())
            .build();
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
    
    private List<AnalysisResponse.StatItem> calculateTagStats(List<Episode> episodes, String tagType) {
        List<Long> episodeIds = episodes.stream()
            .map(Episode::getId)
            .collect(Collectors.toList());
        
        if (episodeIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        Map<Long, Integer> tagCountMap = new HashMap<>();
        int totalItems = 0;
        
        for (Long episodeId : episodeIds) {
            List<Long> tagIds = episodeTagMapper.findTagIdsByEpisodeId(episodeId);
            for (Long tagId : tagIds) {
                Tag tag = tagMapper.selectById(tagId);
                if (tag != null && tagType.equals(tag.getType())) {
                    tagCountMap.put(tagId, tagCountMap.getOrDefault(tagId, 0) + 1);
                    totalItems++;
                }
            }
        }
        
        if (totalItems == 0) {
            return new ArrayList<>();
        }
        
        final int finalTotalItems = totalItems;
        
        return tagCountMap.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(10)
            .map(entry -> {
                Tag tag = tagMapper.selectById(entry.getKey());
                if (tag == null) return null;
                double percentage = Math.round(entry.getValue() * 1000.0 / finalTotalItems) / 10.0;
                return new AnalysisResponse.StatItem(tag.getName(), entry.getValue(), percentage);
            })
            .filter(Objects::nonNull)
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
