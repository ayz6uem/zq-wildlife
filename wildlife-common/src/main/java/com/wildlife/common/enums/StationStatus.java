package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum StationStatus {
    ACTIVE("活跃"),
    INACTIVE("非活跃"),
    MAINTENANCE("维护中"),
    DAMAGED("损坏"),
    STOLEN("被盗");

    private final String description;

    StationStatus(String description) {
        this.description = description;
    }
}
