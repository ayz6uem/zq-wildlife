package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum Confidence {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低");

    private final String description;

    Confidence(String description) {
        this.description = description;
    }
}
