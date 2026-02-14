package com.mindtrack.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mindtrack.entity.EpisodeTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EpisodeTagMapper extends BaseMapper<EpisodeTag> {
    
    @Select("SELECT tag_id FROM episode_tag WHERE episode_id = #{episodeId}")
    List<Long> findTagIdsByEpisodeId(@Param("episodeId") Long episodeId);
    
    @Delete("DELETE FROM episode_tag WHERE episode_id = #{episodeId}")
    void deleteByEpisodeId(@Param("episodeId") Long episodeId);
    
    @Delete("DELETE FROM episode_tag WHERE tag_id = #{tagId}")
    void deleteByTagId(@Param("tagId") Long tagId);
}
