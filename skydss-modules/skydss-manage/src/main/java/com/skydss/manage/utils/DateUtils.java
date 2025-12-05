package com.skydss.manage.utils;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

public class DateUtils {
    /**
     * 计算两个日期之间的小时差
     * @param date1 第一个日期
     * @param date2 第二个日期
     * @return 两个日期之间的小时差
     */
    public static long calculateHoursDifference(Date date1, Date date2) {
        // 将 Date 转换为 Instant
        Instant instant1 = date1.toInstant();
        Instant instant2 = date2.toInstant();

        // 计算两个 Instant 之间的 Duration
        Duration duration = Duration.between(instant1, instant2);

        // 获取小时数
        return duration.toHours();
    }
}
