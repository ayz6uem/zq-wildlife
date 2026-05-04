package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum ActivityPattern {
    DIURNAL("昼行性"),
    NOCTURNAL("夜行性"),
    CREPUSCULAR("晨昏性"),
    CATHMERAL("昼夜活动");

    private final String description;

    ActivityPattern(String description) {
        this.description = description;
    }
}
