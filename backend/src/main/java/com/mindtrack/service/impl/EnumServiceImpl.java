package com.mindtrack.service.impl;

import com.mindtrack.service.EnumService;
import com.mindtrack.vo.EnumsResponse;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class EnumServiceImpl implements EnumService {
    
    private static final List<String> DURATIONS = Arrays.asList("<10min", "10-30min", "30min-1h", "1-2h", ">2h");
    
    @Override
    public EnumsResponse getAllEnums() {
        EnumsResponse response = new EnumsResponse();
        response.setDurations(DURATIONS);
        response.setRecorderTypes(Arrays.asList(
                new EnumsResponse.RecorderType("self", "本人"),
                new EnumsResponse.RecorderType("partner", "伴侣/家人")
        ));
        
        return response;
    }
}
