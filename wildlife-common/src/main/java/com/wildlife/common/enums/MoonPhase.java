package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum MoonPhase {
    NEW_MOON("新月"),
    WAXING_CRESCENT("蛾眉月"),
    FIRST_QUARTER("上弦月"),
    WAXING_GIBBOUS("盈凸月"),
    FULL_MOON("满月"),
    WANING_GIBBOUS("亏凸月"),
    LAST_QUARTER("下弦月"),
    WANING_CRESCENT("残月");

    private final String description;

    MoonPhase(String description) {
        this.description = description;
    }
}
