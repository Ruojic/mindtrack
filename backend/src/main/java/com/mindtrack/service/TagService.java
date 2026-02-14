package com.mindtrack.service;

import com.mindtrack.dto.TagRequest;
import com.mindtrack.vo.TagResponse;

import java.util.List;

public interface TagService {
    
    List<TagResponse> getTags(Long patientId, String type);
    
    TagResponse createTag(TagRequest request);
    
    TagResponse updateTag(Long id, String name);
    
    void deleteTag(Long id);
}
