package com.skydss.flightcontrol.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 无人机状态枚举
 */
@Getter
@AllArgsConstructor
public enum DroneStatusEnum {
    OFFLINE(-1, "离线"),
    CLOSE(0, "关机"),
    OPEN(1, "开机"),
    READY(3, "就绪"),
    TAKE_OFF(4, "起飞"),
    FLYING(5, "空中飞行"),
    HOVER(6, "悬停"),
    RETURN_BASE(7, "返航");

    private final Integer statu;
    private final String desc;

    /**
     * 判断是否为在线状态（非离线和关机）
     */
    public boolean isOnline() {
        return this != OFFLINE && this != CLOSE;
    }

    /**
     * 判断是否为飞行状态
     */
    public boolean isFlying() {
        return this == FLYING;
    }

    /**
     * 根据状态码获取枚举实例
     */
    public static DroneStatusEnum getByStatu(Integer statu) {
        for (DroneStatusEnum droneStatusEnum : values()) {
            if (droneStatusEnum.statu.equals(statu)) {
                return droneStatusEnum;
            }
        }
        return OFFLINE; // 默认视为离线
    }

}