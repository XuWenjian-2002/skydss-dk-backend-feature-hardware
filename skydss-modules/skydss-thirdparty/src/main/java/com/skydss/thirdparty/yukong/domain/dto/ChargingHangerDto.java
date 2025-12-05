package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 充电机场信息 - 继承基础机场信息并扩展特定字段
 */
@Data
public class ChargingHangerDto extends BaseHangarDto {
    private String outVideo; // 舱外视频：0-无，1-有
    private String hangarDoor; // 机场门状态：open-打开，close-关闭，error-异常
    private String hangerBar; // 推杆状态：open-打开，close-关闭，error-异常
    private String hangerTdBar; // 上下推杠状态：open-打开，close-关闭，error-异常
    private String hangerLrBar; // 左右推杠状态：open-打开，close-关闭，error-异常
    private String airCondition; // 空调状态：open-打开，close-关闭，error-异常
    private String chargeState; // 充电状态：close-关机，charging-充电，standby-待机，takeoff-开机，outage-充电箱断电
    private String uavController; // 无人机手柄状态：open-打开，close-关闭，error-异常
    private float windSpeed; // 风速（m/s）
    private String windDirection; // 风向：北风、东北风等
    private int rain; // 是否下雨：0-无雨，1-有雨
    private int batteryValue; // 无人机电量状态
    private InstructDTO instructList; // 指令按钮名称及指令号
}
