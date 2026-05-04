package com.wildlife.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wildlife.common.enums.ProjectStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_survey_project")
public class SurveyProject {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String region;

    private String protectedArea;

    private String principalInvestigator;

    private LocalDate startDate;

    private LocalDate endDate;

    private String objective;

    @TableField("status")
    private ProjectStatus status;

    private String projectCode;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
