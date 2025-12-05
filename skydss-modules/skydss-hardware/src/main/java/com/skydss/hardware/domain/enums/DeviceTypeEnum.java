package com.skydss.hardware.domain.enums;

import java.util.Arrays;

public enum DeviceTypeEnum {
    DOCK("DOCK", "机场"),
    BOX("BOX", "云盒"),
    PAYLOAD("PAYLOAD", "挂载设备"),
    DRONE("DRONE", "无人机"),
    OTHER("OTHER", "其它设备");

    private final String code;
    private final String name;

    DeviceTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public static DeviceTypeEnum fromCode(String code) {
        if (code == null) throw new IllegalArgumentException("设备类型编码不能为空");
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("不支持的设备类型: " + code));
    }
}
