package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum TriggerType {
    MOTION("运动触发"),
    TIME_LAPSE("定时拍摄"),
    MANUAL("手动拍摄");

    private final String description;

    TriggerType(String description) {
        this.description = description;
    }
}
