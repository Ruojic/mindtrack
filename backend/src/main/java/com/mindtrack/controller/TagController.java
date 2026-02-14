package com.mindtrack.controller;

import com.mindtrack.common.Result;
import com.mindtrack.dto.TagRequest;
import com.mindtrack.service.TagService;
import com.mindtrack.vo.TagResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    
    private final TagService tagService;
    
    @GetMapping
    public Result<List<TagResponse>> getTags(
            @RequestParam Long patientId,
            @RequestParam(required = false) String type) {
        return Result.success(tagService.getTags(patientId, type));
    }
    
    @PostMapping
    public Result<TagResponse> createTag(@Valid @RequestBody TagRequest request) {
        return Result.success(tagService.createTag(request));
    }
    
    @PutMapping("/{id}")
    public Result<TagResponse> updateTag(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String name = body.get("name");
        return Result.success(tagService.updateTag(id, name));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success(null);
    }
}
