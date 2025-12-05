package com.skydss.flightservice.constant;

/**
 * @author yjh
 * @since 2025/7/23
 */
public final class RedisConst {

    private RedisConst() {

    }
    public static final String PREFIX = "FLIGHTSERVICE";

    public static final String DELIMITER = ":";

    public static final String DRONE_AIRLINE_CHANGE_FAIL_TASK_PLAN_ID = PREFIX + DELIMITER + "DRONE_AIRLINE_CHANGE_FAIL_TASK_PLAN_ID";

}