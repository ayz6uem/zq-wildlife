package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum Behavior {
    FEEDING("觅食"),
    RESTING("休息"),
    MOVING("移动"),
    MATING("交配"),
    TERRITORIAL("领地行为"),
    GROOMING("梳理"),
    DRINKING("饮水");

    private final String description;

    Behavior(String description) {
        this.description = description;
    }
}
