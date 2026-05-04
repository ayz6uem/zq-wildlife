package com.wildlife.dto;

import com.wildlife.common.enums.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class IdentificationDTO {
    private Long id;

    private Long imageId;

    @NotNull(message = "物种ID不能为空")
    private Long speciesId;

    private String commonName;

    private String scientificName;

    private Integer individualCount;

    private AgeClass ageClass;

    private Sex sex;

    private Behavior behavior;

    private IdentificationMethod identificationMethod;

    private Confidence confidence;

    private String identifiedBy;

    private LocalDateTime identifiedAt;

    private Verified verified;

    private String verifiedBy;

    private LocalDateTime verifiedAt;

    private String notes;
}
