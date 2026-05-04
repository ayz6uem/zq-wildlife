package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum HabitatType {
    FOREST("森林"),
    GRASSLAND("草原"),
    WETLAND("湿地"),
    DESERT("沙漠"),
    RIPARIAN("河岸带"),
    ROCKY("岩石区");

    private final String description;

    HabitatType(String description) {
        this.description = description;
    }
}
