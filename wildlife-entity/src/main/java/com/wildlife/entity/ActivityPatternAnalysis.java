package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_activity_pattern_analysis")
public class ActivityPatternAnalysis {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long speciesId;

    private Long projectId;

    private Long stationId;

    private Integer totalDetections;

    private Double diurnalPercent;

    private Double nocturnalPercent;

    private Double crepuscularPercent;

    private Integer peakActivityHour;

    private String seasonalPattern;

    private LocalDateTime analyzedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableLogic
    private Boolean deleted;
}
