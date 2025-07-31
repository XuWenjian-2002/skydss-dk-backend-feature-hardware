package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 大疆机库信息 - 继承基础机场信息并扩展特定字段
 */
@Data
public class DJIHangarDto extends BaseHangarDto {
    private int outVideo; // 舱外视频：0-无，1-有
    private int chargeState; // 充电状态：0-空闲，1-充电中
    private int capacityPercent; // 电量百分比
    private int modeCode; // 机场状态："0":"空闲中","1":"现场调试","2":"远程调试","3":"固件升级中","4":"作业中"
    private int coverState; // 舱盖状态："0":"关闭","1":"打开","2":"半开","3":"舱盖状态异常"
    private int putterState; // 推杆状态："0":"关闭","1":"打开","2":"半开","3":"推杆状态异常"
    private int supplementLightState; // 补光灯状态："0":"关闭","1":"打开"
    private int droneInDock; // 飞机是否在舱："0":"舱外","1":"舱内"
    private int alarmState; // 声光报警状态："0":"关闭","1":"开启"
    private int jobNumber; // 累计作业次数
    private float temperature; // 舱内温度
    private float humidity; // 舱内湿度
    private int accTime; // 累计运行时长（秒）
    private float environmentTemperature; // 环境温度
    private float windSpeed; // 风速（米每秒）
    private int rainfall; // 降雨量："0":"无雨","1":"小雨","2":"中雨","3":"大雨"
    private int airMode; // 空调模式："0":"空闲","1":"制冷","2":"加热","3":"除湿"
    private int remainUpload; // 待上传数量
    private InstructDTO instructList; // 指令按钮名称及指令号
}
