package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_species_identification")
public class SpeciesIdentification {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long imageId;

    private Long speciesId;

    private String commonName;

    private String scientificName;

    private Integer individualCount;

    @TableField("age_class")
    private AgeClass ageClass;

    @TableField("sex")
    private Sex sex;

    @TableField("behavior")
    private Behavior behavior;

    @TableField("identification_method")
    private IdentificationMethod identificationMethod;

    @TableField("confidence")
    private Confidence confidence;

    private String identifiedBy;

    private LocalDateTime identifiedAt;

    @TableField("verified")
    private Verified verified;

    private String verifiedBy;

    private LocalDateTime verifiedAt;

    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
