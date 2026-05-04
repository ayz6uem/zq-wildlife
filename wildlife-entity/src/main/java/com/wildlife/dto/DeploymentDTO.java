package com.wildlife.dto;

import com.wildlife.common.enums.DeploymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
public class DeploymentDTO {
    private Long id;

    @NotNull(message = "站点ID不能为空")
    private Long stationId;

    @NotBlank(message = "相机ID不能为空")
    private String cameraId;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    private LocalDate endDate;

    private Integer sdCardCapacityGb;

    private String batteryType;

    private Map<String, Object> settings;

    private DeploymentStatus status;
}
