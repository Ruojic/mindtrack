package com.mindtrack.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindtrack.entity.Episode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface EpisodeMapper extends BaseMapper<Episode> {
    
    @Select("SELECT HOUR(episode_time) as hour, COUNT(*) as count FROM episode " +
            "WHERE patient_id = #{patientId} " +
            "GROUP BY HOUR(episode_time) ORDER BY hour")
    List<Map<String, Object>> countByHour(Long patientId);
    
    @Select("SELECT intensity, COUNT(*) as count FROM episode " +
            "WHERE patient_id = #{patientId} " +
            "GROUP BY intensity ORDER BY intensity")
    List<Map<String, Object>> countByIntensity(Long patientId);
}
