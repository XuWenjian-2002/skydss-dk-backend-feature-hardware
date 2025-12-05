package com.skydss.manage.enums;

public enum MissionApprovalStatus {
    PENDING("0", "待审核"),
    APPROVED("1", "审核通过"),
    REJECTED("2", "已拒绝"),
    COMPLETED("3", "已完成");

    private String code;
    private String description;

    MissionApprovalStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
