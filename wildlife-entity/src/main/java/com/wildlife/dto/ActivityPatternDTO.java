package com.wildlife.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ActivityPatternDTO {
    private Long speciesId;
    private String speciesName;
    private Long projectId;
    private Long stationId;
    private Integer totalDetections;
    private Double diurnalPercent;
    private Double nocturnalPercent;
    private Double crepuscularPercent;
    private Integer peakActivityHour;
    private Map<String, Object> seasonalPattern;
    private List<Integer> hourlyDistribution;
}
