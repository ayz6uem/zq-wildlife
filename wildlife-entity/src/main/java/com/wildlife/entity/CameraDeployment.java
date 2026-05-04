package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.DeploymentStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_camera_deployment")
public class CameraDeployment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long stationId;

    private String cameraId;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer sdCardCapacityGb;

    private String batteryType;

    private String settings;

    @TableField("status")
    private DeploymentStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
