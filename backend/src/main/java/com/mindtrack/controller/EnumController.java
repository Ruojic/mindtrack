package com.mindtrack.controller;

import com.mindtrack.common.Result;
import com.mindtrack.service.EnumService;
import com.mindtrack.vo.EnumsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnumController {
    
    private final EnumService enumService;
    
    @GetMapping("/enums")
    public Result<EnumsResponse> getAllEnums() {
        EnumsResponse response = enumService.getAllEnums();
        return Result.success(response);
    }
}
