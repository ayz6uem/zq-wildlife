package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.VisitPurpose;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_station_visit")
public class StationVisit {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long stationId;

    private LocalDate visitDate;

    private Long visitorId;

    @TableField("purpose")
    private VisitPurpose purpose;

    private String cameraStatus;

    private Integer batteryLevel;

    private String sdCardStatus;

    private Double sdCardUsedGb;

    private Boolean imagesReplaced;

    private Boolean batteriesReplaced;

    private String notes;

    private String wildlifeSigns;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
