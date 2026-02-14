package com.mindtrack.service.impl;

import com.mindtrack.service.EnumService;
import com.mindtrack.vo.EnumsResponse;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class EnumServiceImpl implements EnumService {
    
    private static final List<String> DURATIONS = Arrays.asList("<10min", "10-30min", ">30min");
    
    private static final List<String> TRIGGERS = Arrays.asList(
            "争吵", "被否定", "工作压力", "家庭相关", "生理因素", "无明显诱因"
    );
    
    private static final List<String> EMOTION_TYPES = Arrays.asList(
            "易怒", "崩溃大哭", "冷漠", "自责", "攻击性", "回避沟通"
    );
    
    private static final List<String> BEHAVIORS = Arrays.asList(
            "指责他人", "情绪失控", "冷战", "过度解释", "离开现场", "自伤倾向"
    );
    
    @Override
    public EnumsResponse getAllEnums() {
        EnumsResponse response = new EnumsResponse();
        response.setDurations(DURATIONS);
        response.setTriggers(TRIGGERS);
        response.setEmotionTypes(EMOTION_TYPES);
        response.setBehaviors(BEHAVIORS);
        response.setRecorderTypes(Arrays.asList(
                new EnumsResponse.RecorderType("self", "本人"),
                new EnumsResponse.RecorderType("partner", "伴侣/家人")
        ));
        
        return response;
    }
}
