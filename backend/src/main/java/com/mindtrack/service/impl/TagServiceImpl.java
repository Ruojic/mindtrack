package com.mindtrack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mindtrack.dto.TagRequest;
import com.mindtrack.entity.Tag;
import com.mindtrack.exception.BusinessException;
import com.mindtrack.mapper.EpisodeTagMapper;
import com.mindtrack.mapper.TagMapper;
import com.mindtrack.service.TagService;
import com.mindtrack.vo.TagResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {
    
    private final TagMapper tagMapper;
    private final EpisodeTagMapper episodeTagMapper;
    
    @Override
    public List<TagResponse> getTags(Long patientId, String type) {
        List<Tag> tags;
        if (type != null && !type.isEmpty()) {
            tags = tagMapper.findByPatientAndType(patientId, type);
        } else {
            tags = tagMapper.findByPatient(patientId);
        }
        
        return tags.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public TagResponse createTag(TagRequest request) {
        if (!isValidType(request.getType())) {
            throw new BusinessException("无效的标签类型");
        }
        
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getType, request.getType())
               .eq(Tag::getName, request.getName())
               .and(w -> w.eq(Tag::getIsSystem, true)
                          .or()
                          .eq(Tag::getPatientId, request.getPatientId()));
        
        Tag existing = tagMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("标签已存在");
        }
        
        Tag tag = new Tag();
        tag.setType(request.getType());
        tag.setName(request.getName());
        tag.setIsSystem(false);
        tag.setPatientId(request.getPatientId());
        
        tagMapper.insert(tag);
        
        return toResponse(tag);
    }
    
    @Override
    @Transactional
    public TagResponse updateTag(Long id, String name) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        
        if (tag.getIsSystem()) {
            throw new BusinessException("系统标签不可修改");
        }
        
        tag.setName(name);
        tagMapper.updateById(tag);
        
        return toResponse(tag);
    }
    
    @Override
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        
        if (tag.getIsSystem()) {
            throw new BusinessException("系统标签不可删除");
        }
        
        episodeTagMapper.deleteByTagId(id);
        tagMapper.deleteById(id);
    }
    
    private boolean isValidType(String type) {
        return "TRIGGER".equals(type) || "EMOTION".equals(type) || "BEHAVIOR".equals(type);
    }
    
    private TagResponse toResponse(Tag tag) {
        return TagResponse.builder()
            .id(tag.getId())
            .type(tag.getType())
            .name(tag.getName())
            .isSystem(tag.getIsSystem())
            .patientId(tag.getPatientId())
            .createTime(tag.getCreateTime())
            .build();
    }
}
