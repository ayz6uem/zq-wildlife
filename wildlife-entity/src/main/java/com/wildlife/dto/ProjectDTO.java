package com.wildlife.dto;

import com.wildlife.common.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProjectDTO {
    private Long id;

    @NotBlank(message = "项目名称不能为空")
    private String name;

    private String region;

    private String protectedArea;

    private String principalInvestigator;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    private LocalDate endDate;

    private String objective;

    private ProjectStatus status;

    private String projectCode;
}
