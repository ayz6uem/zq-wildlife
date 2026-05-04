package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum IdentificationMethod {
    HUMAN("人工识别"),
    AI_ASSISTED("AI辅助识别");

    private final String description;

    IdentificationMethod(String description) {
        this.description = description;
    }
}
