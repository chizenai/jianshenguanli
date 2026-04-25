package com.fitness.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("workout_preset")
public class WorkoutPreset {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String category;
    private Integer duration;
    private BigDecimal caloriesPerMinute;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
