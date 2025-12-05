package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 换电机库信息 - 继承基础机场信息并扩展特定字段
 */
@Data
public class BatterySwapHangarDto extends BaseHangarDto{
    private int outVideo; // 舱外视频：0-无，1-有
    private int inVideo; // 舱内视频：0-无，1-有
    private int flowState; // 机场状态:0-未知，11-飞起准备等
    private int roofState; // 舱门状态：0-未知，1-已打开到位等
    private float windSpeed; // 风速（m/s）
    private int windDirection; // 风向：1-北风，2-东北风等
    private boolean raining; // 是否雨雪天气
    private float temperature; // 温度（C）
    private float humidity; // 湿度（%RH）
    private int[] chargeStatus; // 各组电池仓状态
    private int gpsValid; // GPS是否有效：0-无效，1-有效
    private InstructDTO instructList; // 指令按钮名称及指令号
}
