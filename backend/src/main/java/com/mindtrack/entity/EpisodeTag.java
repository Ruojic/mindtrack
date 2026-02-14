package com.mindtrack.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("episode_tag")
public class EpisodeTag {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("episode_id")
    private Long episodeId;
    
    @TableField("tag_id")
    private Long tagId;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}
