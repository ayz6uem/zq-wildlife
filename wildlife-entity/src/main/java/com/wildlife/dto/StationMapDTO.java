package com.wildlife.dto;

import com.wildlife.common.enums.StationStatus;
import lombok.Data;

@Data
public class StationMapDTO {
    private Long id;
    private String stationCode;
    private Double longitude;
    private Double latitude;
    private StationStatus status;
    private String habitatType;
    private Long projectId;
    private String projectName;
}
