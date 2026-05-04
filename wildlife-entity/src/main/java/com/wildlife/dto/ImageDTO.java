package com.wildlife.dto;

import com.wildlife.common.enums.ImageType;
import com.wildlife.common.enums.MoonPhase;
import com.wildlife.common.enums.TriggerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class ImageDTO {
    private Long id;

    private Long deploymentId;

    @NotNull(message = "站点ID不能为空")
    private Long stationId;

    @NotBlank(message = "文件名不能为空")
    private String fileName;

    private String filePath;

    private String thumbnailPath;

    private LocalDate captureDate;

    private LocalTime captureTime;

    private Long fileSize;

    private ImageType imageType;

    private Integer durationSeconds;

    private Double temperature;

    private MoonPhase moonPhase;

    private TriggerType triggerType;

    private String imageGroup;

    private Boolean hasIdentification;

    private List<IdentificationDTO> identifications;
}
