package com.skydss.dataaccess.dji.remotedebug.model.enums;

import com.dji.sdk.cloudapi.debug.DebugMethodEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.skydss.dataaccess.dji.control.model.dto.ReturnHomeCancelState;
import com.skydss.dataaccess.dji.control.model.dto.ReturnHomeState;
import com.skydss.dataaccess.dji.control.service.impl.RemoteDebugHandler;
import com.skydss.dataaccess.dji.remotedebug.model.dto.*;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @version 1.3
 */
@Getter
public enum RemoteDebugMethodEnum {

    //调试模式开启
    DEBUG_MODE_OPEN(DebugMethodEnum.DEBUG_MODE_OPEN, false, RemoteDebugOpenState.class),

    //调试模式关闭
    DEBUG_MODE_CLOSE(DebugMethodEnum.DEBUG_MODE_CLOSE, false, null),

    //打开补光灯
    SUPPLEMENT_LIGHT_OPEN(DebugMethodEnum.SUPPLEMENT_LIGHT_OPEN, false, null),

    //关闭补光灯
    SUPPLEMENT_LIGHT_CLOSE(DebugMethodEnum.SUPPLEMENT_LIGHT_CLOSE, false, null),

    RETURN_HOME("return_home", false, ReturnHomeState.class),

    RETURN_HOME_CANCEL("return_home_cancel", false, ReturnHomeCancelState.class),

    //机场重启
    DEVICE_REBOOT(DebugMethodEnum.DEVICE_REBOOT, true, null),

    //飞行器开机
    DRONE_OPEN(DebugMethodEnum.DRONE_OPEN, true, null),

    //飞行器关机
    DRONE_CLOSE(DebugMethodEnum.DRONE_CLOSE, true, null),

    //飞行器数据格式化
    DRONE_FORMAT(DebugMethodEnum.DRONE_FORMAT, true, null),

    //机场数据格式化
    DEVICE_FORMAT(DebugMethodEnum.DEVICE_FORMAT, true, null),

    //打开舱盖
    COVER_OPEN(DebugMethodEnum.COVER_OPEN, true, null),

    //关闭舱盖
    COVER_CLOSE(DebugMethodEnum.COVER_CLOSE, true, null),

    //强制关舱盖
    COVER_FORCE_CLOSE(DebugMethodEnum.COVER_FORCE_CLOSE, true, null),

    //推杆展开 大疆机场1
    PUTTER_OPEN(DebugMethodEnum.PUTTER_OPEN, true, null),

    //推杆闭合 大疆机场1
    PUTTER_CLOSE(DebugMethodEnum.PUTTER_CLOSE, true, null),

    //打开充电
    CHARGE_OPEN(DebugMethodEnum.CHARGE_OPEN, true, null),

    //关闭充电
    CHARGE_CLOSE(DebugMethodEnum.CHARGE_CLOSE, true, null),

    //电池保养状态切换
    BATTERY_MAINTENANCE_SWITCH(DebugMethodEnum.BATTERY_MAINTENANCE_SWITCH, false, BatteryMaintenance.class),

    //机场声光报警开关
    ALARM_STATE_SWITCH(DebugMethodEnum.ALARM_STATE_SWITCH, false, AlarmState.class),

    //电池运行模式切换
    BATTERY_STORE_MODE_SWITCH(DebugMethodEnum.BATTERY_STORE_MODE_SWITCH, false, BatteryStoreMode.class),

    //增强图传开关
    SDR_WORK_MODE_SWITCH(DebugMethodEnum.SDR_WORKMODE_SWITCH, false, LinkWorkMode.class),

    //机场空调工作模式切换
    AIR_CONDITIONER_MODE_SWITCH(DebugMethodEnum.AIR_CONDITIONER_MODE_SWITCH, false, AirConditionerMode.class),

    //eSIM激活 大疆机场2
    ESIM_ACTIVATE(DebugMethodEnum.ESIM_ACTIVATE, false, EsimMode.class),

    //eSIM 和 SIM 切换 大疆机场2
    SIM_SLOT_SWITCH(DebugMethodEnum.SIM_SLOT_SWITCH, false, EsimMode.class),

    //eSIM 的运营商切换 大疆机场2
    ESIM_OPERATOR_SWITCH(DebugMethodEnum.ESIM_OPERATOR_SWITCH, false, EsimMode.class),

    ;

    private DebugMethodEnum debugMethodEnum;

    private String method;

    private boolean progress;
    
    private Class<? extends RemoteDebugHandler> clazz;

    RemoteDebugMethodEnum(DebugMethodEnum debugMethodEnum, boolean progress, Class<? extends RemoteDebugHandler> clazz) {
        this.debugMethodEnum = debugMethodEnum;
        this.progress = progress;
        this.clazz = clazz;
        this.method = debugMethodEnum.getMethod();
    }

    RemoteDebugMethodEnum(String method, boolean progress, Class<? extends RemoteDebugHandler> clazz) {
        this.debugMethodEnum = null;
        this.progress = progress;
        this.clazz = clazz;
        this.method = method;
    }

    /**
     * 根据方法名查找对应的远程调试方法枚举
     *
     * @param method 方法名，用于查找对应的枚举值
     * @return 返回匹配的RemoteDebugMethodEnum枚举值
     * @throws
     */
    @JsonCreator
    public static RemoteDebugMethodEnum find(String method) {

        //获取所有枚举值。过滤出 method 或 debugMethodEnum.getMethod() 等于传入 method 的枚举值。
        return Arrays.stream(values())
                .filter(methodEnum -> methodEnum.method.equals(method)
                        || (Objects.nonNull(methodEnum.debugMethodEnum)
                            && methodEnum.debugMethodEnum.getMethod().equals(method)))
                .findAny()
                .orElseThrow();
    }

}
