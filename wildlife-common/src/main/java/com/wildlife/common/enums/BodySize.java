package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum BodySize {
    SMALL("小型"),
    MEDIUM("中型"),
    LARGE("大型");

    private final String description;

    BodySize(String description) {
        this.description = description;
    }
}
