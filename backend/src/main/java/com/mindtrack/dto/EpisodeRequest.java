package com.mindtrack.dto;

import lombok.Data;
import java.util.List;

@Data
public class EpisodeRequest {
    private String recorderType;
    private String episodeTime;
    private Integer intensity;
    private String duration;
    private List<Long> triggerIds;
    private List<Long> emotionIds;
    private List<Long> behaviorIds;
    private String description;
}
