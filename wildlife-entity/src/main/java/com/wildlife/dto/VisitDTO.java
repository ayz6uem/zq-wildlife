package com.wildlife.dto;

import com.wildlife.common.enums.VisitPurpose;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class VisitDTO {
    private Long id;

    @NotNull(message = "站点ID不能为空")
    private Long stationId;

    private LocalDate visitDate;

    private Long visitorId;

    private VisitPurpose purpose;

    private String cameraStatus;

    private Integer batteryLevel;

    private String sdCardStatus;

    private Double sdCardUsedGb;

    private Boolean imagesReplaced;

    private Boolean batteriesReplaced;

    private String notes;

    private List<Map<String, Object>> wildlifeSigns;
}
