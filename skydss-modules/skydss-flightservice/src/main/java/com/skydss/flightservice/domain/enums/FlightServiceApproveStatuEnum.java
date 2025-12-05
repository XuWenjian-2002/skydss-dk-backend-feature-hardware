package com.skydss.flightservice.domain.enums;

import java.util.Arrays;

public enum FlightServiceApproveStatuEnum {
    PENDING_APPROVAL(2, "待审批"),
    APPROVED(3, "审批通过"),
    NOT_APPROVED(4, "审批不通过");

    private final Integer code;
    private final String description;

    FlightServiceApproveStatuEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static FlightServiceApproveStatuEnum fromCode(Integer code) {
        if (code == null) {
            throw new IllegalArgumentException("任务类型编码不能为空");
        }
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("不支持的任务类型: " + code));
    }
}
