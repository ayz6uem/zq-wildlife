package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.ImageType;
import com.wildlife.common.enums.MoonPhase;
import com.wildlife.common.enums.TriggerType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@TableName("t_wildlife_image")
public class WildlifeImage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deploymentId;

    private Long stationId;

    private String fileName;

    private String filePath;

    private String thumbnailPath;

    private LocalDate captureDate;

    private LocalTime captureTime;

    private Long fileSize;

    @TableField("image_type")
    private ImageType imageType;

    private Integer durationSeconds;

    private Double temperature;

    @TableField("moon_phase")
    private MoonPhase moonPhase;

    @TableField("trigger_type")
    private TriggerType triggerType;

    private String imageGroup;

    private Boolean hasIdentification;

    @TableField(fill = FieldFill.INSERT)
    private java.time.LocalDateTime createdAt;

    @TableLogic
    private Boolean deleted;
}
