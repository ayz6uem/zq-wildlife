package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum VisitPurpose {
    SETUP("安装"),
    MAINTENANCE("维护"),
    RETRIEVAL("回收"),
    DATA_DOWNLOAD("数据下载");

    private final String description;

    VisitPurpose(String description) {
        this.description = description;
    }
}
