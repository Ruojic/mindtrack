package com.mindtrack.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagResponse {
    
    private Long id;
    private String type;
    private String name;
    private Boolean isSystem;
    private Long patientId;
    private LocalDateTime createTime;
}
