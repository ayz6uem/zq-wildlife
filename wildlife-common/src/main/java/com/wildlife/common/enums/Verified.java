package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum Verified {
    YES("已审核"),
    NO("未审核");

    private final String description;

    Verified(String description) {
        this.description = description;
    }
}
