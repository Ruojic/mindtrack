package com.mindtrack.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class EpisodeRequest {
    private String recorderType;
    private String episodeTime;
    private Integer intensity;
    private String duration;
    private List<String> triggers;
    private List<String> emotionTypes;
    private List<String> behaviors;
    private String description;
}
