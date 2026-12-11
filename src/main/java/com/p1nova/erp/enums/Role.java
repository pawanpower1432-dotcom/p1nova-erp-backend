package com.p1nova.erp.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {
    CEO,
    MANAGER,
    HR,
    TEAM_LEAD,
    EMPLOYEE,
    DEMO_VIEWER;

    @JsonCreator
    public static Role fromString(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Role cannot be empty");
        }

        for (Role role : Role.values()) {
            if (role.name().equalsIgnoreCase(value.trim())) {
                return role;
            }
        }

        throw new IllegalArgumentException("Invalid role: " + value);
    }
}