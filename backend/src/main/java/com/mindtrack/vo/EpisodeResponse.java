package com.mindtrack.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EpisodeResponse {
    
    private Long id;
    private Long patientId;
    private String recorderType;
    private LocalDateTime episodeTime;
    private Integer intensity;
    private String duration;
    private List<TagInfo> triggers;
    private List<TagInfo> emotions;
    private List<TagInfo> behaviors;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
