package com.skydss.dataaccess.dji.monitor.dto;

import lombok.Data;

@Data
public class RealTimeSummary {
    /**
     * 告警事件
     */
    private Integer alarmEvent;
    /**
     * 探测设备
     */
    private Integer detectionEquipment;
    /**
     * 机巢
     */
    private Integer dock;
    /**
     * 飞行中
     */
    private Integer flying;
    /**
     * 待处理
     */
    private Integer pending;
    /**
     * 运行中
     */
    private Integer running;
    /**
     * 总里程
     */
    private Integer totalDistance;
    /**
     * 总架次
     */
    private Integer totalFlightSorties;
}