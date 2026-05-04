package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum AgeClass {
    ADULT("成体"),
    SUBADULT("亚成体"),
    JUVENILE("幼体"),
    UNKNOWN("未知");

    private final String description;

    AgeClass(String description) {
        this.description = description;
    }
}
