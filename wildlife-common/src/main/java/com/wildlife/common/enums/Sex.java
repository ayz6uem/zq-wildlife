package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum Sex {
    MALE("雄性"),
    FEMALE("雌性"),
    UNKNOWN("未知");

    private final String description;

    Sex(String description) {
        this.description = description;
    }
}
