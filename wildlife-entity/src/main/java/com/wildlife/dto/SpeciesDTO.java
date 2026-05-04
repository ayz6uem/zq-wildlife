package com.wildlife.dto;

import com.wildlife.common.enums.ActivityPattern;
import com.wildlife.common.enums.BodySize;
import com.wildlife.common.enums.ConservationStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class SpeciesDTO {
    private Long id;

    @NotBlank(message = "中文名不能为空")
    private String commonName;

    @NotBlank(message = "学名不能为空")
    private String scientificName;

    private String family;

    private String orderName;

    private ConservationStatus conservationStatus;

    private BodySize bodySize;

    private ActivityPattern activityPattern;

    private String description;

    private List<String> images;
}
