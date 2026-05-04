package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum ProjectStatus {
    PLANNING("规划中"),
    ACTIVE("进行中"),
    COMPLETED("已完成"),
    DATA_ANALYSIS("数据分析中");

    private final String description;

    ProjectStatus(String description) {
        this.description = description;
    }
}
