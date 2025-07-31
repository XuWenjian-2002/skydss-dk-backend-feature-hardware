package com.skydss.dataaccess.dji.manage.model.enums;

import com.dji.sdk.cloudapi.property.PropertySetEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import com.skydss.dataaccess.dji.manage.model.receiver.*;

import java.util.Arrays;

/**
 * @version 1.3
 */
public enum PropertySetFieldEnum {

    ////飞行器夜航灯状态  M30/M30T/M3D/M3TD/M4D/M4TD设备属性  {"0":"关闭","1":"打开"}
    NIGHT_LIGHTS_STATE(PropertySetEnum.NIGHT_LIGHTS_STATE, NightLightsStateReceiver.class),

    //飞行器限高 M30/M30T/M3D/M3TD/M4D/M4TD设备属性  {"max":"1500","min":"20","step":"1","unit_name":"米 / m"}
    HEIGHT_LIMIT(PropertySetEnum.HEIGHT_LIMIT, HeightLimitReceiver.class),

    //飞行器限远状态 M30/M30T 设备属性
    DISTANCE_LIMIT_STATUS(PropertySetEnum.DISTANCE_LIMIT_STATUS, DistanceLimitStatusReceiver.class),

    //飞行器避障状态   M30/M30T/M3D/M3TD/M4D/M4TD设备属性
    OBSTACLE_AVOIDANCE(PropertySetEnum.OBSTACLE_AVOIDANCE, ObstacleAvoidanceReceiver.class),

    //返航高度	{"max":500,"min":20,"unit_name":"米 / m"} M30/M30T 设备属性
    RTH_ALTITUDE(PropertySetEnum.RTH_ALTITUDE, RthAltitudeReceiver.class),

    //遥控器失控动作	enum_int	{"0":"悬停","1":"着陆(降落)","2":"返航"}    M30/M30T 设备属性
    OUT_OF_CONTROL_ACTION(PropertySetEnum.OUT_OF_CONTROL_ACTION, OutOfControlActionReceiver.class),

    EXIT_WAYLINE_WHEN_RC_LOST(PropertySetEnum.EXIT_WAYLINE_WHEN_RC_LOST, ExitWaylineWhenRcLostReceiver.class),

//    THERMAL_CURRENT_PALETTE_STYLE(PropertySetEnum.THERMAL_CURRENT_PALETTE_STYLE, ThermalCurrentPaletteStyleReceiver.class),

    THERMAL_GAIN_MODE(PropertySetEnum.THERMAL_GAIN_MODE, ThermalGainModeReceiver.class),

    THERMAL_ISOTHERM_STATE(PropertySetEnum.THERMAL_ISOTHERM_STATE, ThermalIsothermStateReceiver.class),

//    THERMAL_ISOTHERM_UPPER_LIMIT(PropertySetEnum.THERMAL_ISOTHERM_UPPER_LIMIT, .class),

//    THERMAL_ISOTHERM_LOWER_LIMIT(PropertySetEnum.THERMAL_ISOTHERM_LOWER_LIMIT, .class),

    ;

    private final PropertySetEnum property;

    private final Class<? extends BasicDeviceProperty> clazz;

    PropertySetFieldEnum(PropertySetEnum property, Class<? extends BasicDeviceProperty> clazz) {
        this.property = property;
        this.clazz = clazz;
    }

    public PropertySetEnum getProperty() {
        return property;
    }

    @JsonValue
    public String getPropertyName() {
        return property.getProperty();
    }

    public Class<? extends BasicDeviceProperty> getClazz() {
        return clazz;
    }

    public static PropertySetFieldEnum find(String property) {
        return Arrays.stream(values()).filter(propertyEnum -> propertyEnum.property.getProperty().equals(property)).findAny()
                .orElseThrow();
    }
}
