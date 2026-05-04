package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum DeploymentStatus {
    ACTIVE("活跃"),
    RETRIEVED("已回收"),
    FAILED("失败");

    private final String description;

    DeploymentStatus(String description) {
        this.description = description;
    }
}
