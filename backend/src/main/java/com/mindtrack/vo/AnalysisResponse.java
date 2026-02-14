package com.mindtrack.vo;

import lombok.Data;
import java.util.List;

@Data
public class AnalysisResponse {
    private Long totalEpisodes;
    private Double avgIntensity;
    private List<StatItem> hourlyDistribution;
    private List<StatItem> triggerStats;
    private List<StatItem> emotionStats;
    private List<StatItem> behaviorStats;
    private List<StatItem> intensityDistribution;
    
    @Data
    public static class StatItem {
        private String name;
        private Integer count;
        private Double percentage;
        
        public StatItem() {}
        
        public StatItem(String name, Integer count, Double percentage) {
            this.name = name;
            this.count = count;
            this.percentage = percentage;
        }
    }
}
