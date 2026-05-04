package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.ActivityPattern;
import com.wildlife.common.enums.BodySize;
import com.wildlife.common.enums.ConservationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_species")
public class Species {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String commonName;

    private String scientificName;

    private String family;

    private String orderName;

    @TableField("conservation_status")
    private ConservationStatus conservationStatus;

    @TableField("body_size")
    private BodySize bodySize;

    @TableField("activity_pattern")
    private ActivityPattern activityPattern;

    private String description;

    private String images;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
