package com.skydss.debugdemo.component.mqtt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * 枚举类 DockModeCodeEnum 定义了大疆机场设备对接模式的代码及其对应的状态。
 * 每个枚举值表示一种特定的对接模式，并通过整数代码进行标识。
 * @author sean
 * @version 1.4
 * @date 2023/2/28
 */
public enum DockModeCodeEnum {

    /** 空闲模式，代码为 0 */
    IDLE(0),

    /** 调试模式，代码为 1 */
    DEBUGGING(1),

    /** 远程调试模式，代码为 2 */
    REMOTE_DEBUGGING(2),

    /** 升级模式，代码为 3 */
    UPGRADING(3),

    /** 工作模式，代码为 4 */
    WORKING(4);

    // 每个枚举值对应的整数代码
    private final int code;

    DockModeCodeEnum(int code) {
        this.code = code;
    }

    @JsonValue
    public int getCode() {
        return code;
    }

    @JsonCreator
    public static DockModeCodeEnum find(int code) {
        // 遍历所有枚举值，查找与给定代码匹配的枚举
        return Arrays.stream(values())
                .filter(modeCode -> modeCode.code == code)
                .findAny()
                .orElse(null); // 或者使用其他适当的默认值
    }

}

