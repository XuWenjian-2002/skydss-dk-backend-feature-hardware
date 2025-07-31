package com.skydss.debugdemo.component.mqtt;

import com.skydss.debugdemo.component.mqtt.common.ChannelName;

import java.util.Arrays;

/**
 * @author sean
 * @version 1.0
 * @date 2022/5/25
 */
public enum ServicesMethodEnum {

    FILEUPLOAD_LIST("fileupload_list", ChannelName.INBOUND_SERVICES_FILEUPLOAD_LIST),

    FILEUPLOAD_START("fileupload_start", ChannelName.INBOUND_SERVICES_FILEUPLOAD_START),

    FILEUPLOAD_UPDATE("fileupload_update", ChannelName.INBOUND_SERVICES_FILEUPLOAD_UPDATE),

    OTA_CREATE("ota_create", ChannelName.INBOUND_SERVICES_OTA_CREATE),

    DEBUG_MODE_OPEN("debug_mode_open", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    DEBUG_MODE_CLOSE("debug_mode_close", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    SUPPLEMENT_LIGHT_OPEN("supplement_light_open", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    SUPPLEMENT_LIGHT_CLOSE("supplement_light_close", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    BATTERY_MAINTENANCE_SWITCH("battery_maintenance_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    AIR_CONDITIONER_MODE_SWITCH("air_conditioner_mode_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    ALARM_STATE_SWITCH("alarm_state_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    BATTERY_STORE_MODE_SWITCH("battery_store_mode_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    DEVICE_REBOOT("device_reboot", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    DRONE_OPEN("drone_open", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    DRONE_CLOSE("drone_close", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    DEVICE_FORMAT("device_format", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    DRONE_FORMAT("drone_format", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    COVER_OPEN("cover_open", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    COVER_CLOSE("cover_close", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    CHARGE_OPEN("charge_open", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    CHARGE_CLOSE("charge_close", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    SDR_WORKMODE_SWITCH("sdr_workmode_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    ESIM_ACTIVATE("esim_activate", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    SIM_SLOT_SWITCH("sim_slot_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    ESIM_OPERATOR_SWITCH("esim_operator_switch", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    COVER_FORCE_CLOSE("cover_force_close", ChannelName.INBOUND_SERVICES_REMOTE_DEBUG),

    UNKNOWN("", ChannelName.DEFAULT);

    private final String method;

    private final String channelName;

    ServicesMethodEnum(String method, String channelName) {
        this.method = method;
        this.channelName = channelName;
    }

    public String getMethod() {
        return method;
    }

    public String getChannelName() {
        return channelName;
    }

    public static ServicesMethodEnum find(String method) {
        return Arrays.stream(ServicesMethodEnum.values())
                .filter(methodEnum -> methodEnum.method.equals(method))
                .findAny().orElse(UNKNOWN);
    }
}
