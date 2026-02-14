package com.mindtrack.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindtrack.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    
    @Select("SELECT * FROM tag WHERE (is_system = 1 OR patient_id = #{patientId}) AND type = #{type} ORDER BY is_system DESC, id ASC")
    List<Tag> findByPatientAndType(@Param("patientId") Long patientId, @Param("type") String type);
    
    @Select("SELECT * FROM tag WHERE (is_system = 1 OR patient_id = #{patientId}) ORDER BY type, is_system DESC, id ASC")
    List<Tag> findByPatient(@Param("patientId") Long patientId);
    
    @Select("SELECT * FROM tag WHERE id = #{id}")
    Tag findById(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) > 0 FROM episode_tag WHERE tag_id = #{tagId}")
    boolean existsEpisodeTag(@Param("tagId") Long tagId);
}
