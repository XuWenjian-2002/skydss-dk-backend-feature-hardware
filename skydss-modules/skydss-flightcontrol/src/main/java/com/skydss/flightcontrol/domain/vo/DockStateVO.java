package com.skydss.flightcontrol.domain.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DockStateVO {

    /**
     * 接收数据时间
     */
    private Long receiveTime;

    /**
     * 机场经度
     */
    private Double longitude;

    /**
     * 机场纬度
     */
    private Double latitude;

    /**
     * 充电状态：0-空闲，1-充电中
     */
    private String droneChargeState;

    /**
     * 电量百分比
     */
    private String droneCcapacityPercent;

    /**
     * 机场状态："0":"空闲中","1":"现场调试","2":"远程调试","3":"固件升级中","4":"作业中"
     */
    private String modeCode;

    /**
     * 飞机是否在舱："0":"舱外","1":"舱内"
     */
    private String droneInDock;

    /**
     * 舱内温度：摄氏度
     */
    private String temperature;

    /**
     * 舱内湿度：%RH
     */
    private String humidity;

    /**
     * 机场累计运行时长：秒
     */
    private Integer accTime;

    /**
     * 环境温度：摄氏度
     */
    private String environmentTemperature;

    /**
     * 风速：米每秒
     */
    private String windSpeed;

    /**
     * 降雨量："0":"无雨","1":"小雨","2":"中雨","3":"大雨"
     */
    private String rainfall;
}
