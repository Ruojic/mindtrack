package com.mindtrack.vo;

import lombok.Data;
import java.util.List;

@Data
public class EnumsResponse {
    private List<String> durations;
    private List<String> triggers;
    private List<String> emotionTypes;
    private List<String> behaviors;
    private List<RecorderType> recorderTypes;
    
    @Data
    public static class RecorderType {
        private String value;
        private String label;
        
        public RecorderType(String value, String label) {
            this.value = value;
            this.label = label;
        }
    }
}
