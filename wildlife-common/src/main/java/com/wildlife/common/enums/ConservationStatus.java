package com.wildlife.common.enums;

import lombok.Getter;

@Getter
public enum ConservationStatus {
    LC("无危", "Least Concern"),
    NT("近危", "Near Threatened"),
    VU("易危", "Vulnerable"),
    EN("濒危", "Endangered"),
    CR("极危", "Critically Endangered"),
    EW("野外灭绝", "Extinct in the Wild"),
    EX("灭绝", "Extinct");

    private final String description;
    private final String fullName;

    ConservationStatus(String description, String fullName) {
        this.description = description;
        this.fullName = fullName;
    }
}
