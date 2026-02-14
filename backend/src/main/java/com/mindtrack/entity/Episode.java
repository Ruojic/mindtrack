package com.mindtrack.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "episode", autoResultMap = true)
public class Episode {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long patientId;
    
    private String recorderType;
    
    private LocalDateTime episodeTime;
    
    private Integer intensity;
    
    private String duration;
    
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> triggers;
    
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> emotionTypes;
    
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> behaviors;
    
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
