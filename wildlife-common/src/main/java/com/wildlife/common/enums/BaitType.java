package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum BaitType {
    NONE("无"),
    CATNIP("猫薄荷"),
    FISH_OIL("鱼油"),
    SOUND_LURE("声音诱捕器");

    private final String description;

    BaitType(String description) {
        this.description = description;
    }
}
