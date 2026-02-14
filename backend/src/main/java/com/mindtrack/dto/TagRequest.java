package com.mindtrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TagRequest {
    
    @NotNull(message = "患者ID不能为空")
    private Long patientId;
    
    @NotBlank(message = "标签类型不能为空")
    private String type;
    
    @NotBlank(message = "标签名称不能为空")
    private String name;
}
