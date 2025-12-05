package com.skydss.flightservice.domain.enums;

import java.util.Arrays;

public enum TaskExecutionStatuEnum {
    TASK_EXCEPTION(-1, "任务异常"),
    PENDING_APPROVAL(0, "待审批"),
    PENDING(1, "待执行"),
    EXECUTING(2, "执行中"),
    PAUSED(3, "已暂停"),
    COMPLETED(4, "已完成"),
    CANCELED(5, "已取消");

    private final Integer code;
    private final String description;

    TaskExecutionStatuEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static TaskExecutionStatuEnum fromCode(Integer code) {
        if (code == null) {
            throw new IllegalArgumentException("任务类型编码不能为空");
        }
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("不支持的任务类型: " + code));
    }
}
