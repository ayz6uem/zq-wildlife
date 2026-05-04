package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.BaitType;
import com.wildlife.common.enums.HabitatType;
import com.wildlife.common.enums.StationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_camera_station")
public class CameraStation {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private String stationCode;

    private String location;

    @TableField("habitat_type")
    private HabitatType habitatType;

    private Integer canopyCover;

    private Double distanceToWater;

    private Double distanceToRoad;

    private LocalDate installationDate;

    private String cameraModel;

    private Integer cameraHeight;

    private Double cameraAngle;

    @TableField("bait_type")
    private BaitType baitType;

    private String lureDescription;

    @TableField("status")
    private StationStatus status;

    private LocalDate lastCheckDate;

    private LocalDate lastImageDate;

    private Boolean needsMaintenance;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
