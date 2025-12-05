package com.skydss.flightservice.domain.enums;

import java.time.LocalDateTime;

public enum TimeRangeEnum {
    DAY(1),     // 近1天
    WEEK(7),    // 近7天
    MONTH(30);  // 近30天

    private final int days;

    TimeRangeEnum(int days) {
        this.days = days;
    }

    public int getDays() {
        return days;
    }

    /**
     * 计算时间范围的起始时间（当天0点）
     */
    public LocalDateTime calculateStartDateTime(LocalDateTime now) {
        LocalDateTime start = now;
        switch (this) {
            case DAY:
                start = now.minusDays(0);
                break;
            case WEEK:
                start = now.minusWeeks(1);
                break;
            case MONTH:
                start = now.minusMonths(1);
                break;
            default:
                // 默认取前1天，可根据业务调整
                start = now.minusDays(1);
                break;
        }
        // 统一设置为当天0点0分0秒
        return start.withHour(0).withMinute(0).withSecond(0).withNano(0);
    }
}