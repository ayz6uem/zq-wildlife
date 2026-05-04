package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum ImageType {
    PHOTO("照片"),
    VIDEO("视频");

    private final String description;

    ImageType(String description) {
        this.description = description;
    }
}
