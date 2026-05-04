package com.wildlife.dto;

import com.wildlife.common.enums.BaitType;
import com.wildlife.common.enums.HabitatType;
import com.wildlife.common.enums.StationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class StationDTO {
    private Long id;

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    private String stationCode;

    private LocationDTO location;

    private HabitatType habitatType;

    private Integer canopyCover;

    private Double distanceToWater;

    private Double distanceToRoad;

    private LocalDate installationDate;

    private String cameraModel;

    private Integer cameraHeight;

    private Double cameraAngle;

    private BaitType baitType;

    private String lureDescription;

    private StationStatus status;

    private LocalDate lastCheckDate;

    private LocalDate lastImageDate;

    private Boolean needsMaintenance;
}
