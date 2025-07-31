package com.skydss.dataaccess.component.mqtt.model;

import lombok.Getter;

/**
 * @author liyuanmin
 */
@Getter
public enum MqttProtocolEnum {

    MQTT("tcp"),

    MQTTS("ssl"),

    WS("ws"),

    WSS("wss");

    String protocol;

    MqttProtocolEnum(String protocol) {
        this.protocol = protocol;
    }

    public String getProtocolAddr() {
        return protocol + "://";
    }
}
