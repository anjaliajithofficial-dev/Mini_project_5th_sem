package com.college.stock.enums;

public enum VisibleStatus {
    PENDING("Pending"),
    APPROVED("Approved"),
    PARTIALLY_ISSUED("Partially Issued"),
    ISSUED("Issued");

    private final String label;

    VisibleStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}