package com.skydss.flightcontrol.domain.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DroneStateVO {

    /**
     * 接收数据时间
     */
    private Long receiveTime;

    /**
     * DRC链路的状态
     */
    private String drcState;

    /**
     * 无人机状态
     */
    private String modeCode;

    /**
     * 绝对高度(海拔高)
     */
    private Double absoluteHeight;

    /**
     * 相对起飞点高度
     */
    private Double relativeHeight;

    /**
     * 当前位置经度
     */
    private Double longitude;

    /**
     * 当前位置纬度
     */
    private Double latitude;

    /**
     * 俯仰轴角度
     */
    private Double pitch;

    /**
     * 横滚轴角度
     */
    private Double roll;

    /**
     * 偏航轴角度
     */
    private Double yaw;

    /**
     * 水平速度
     */
    private Double horizontalSpeed;

    /**
     * 垂直速度
     */
    private Double verticalSpeed;

    /**
     * 信号档
     */
    private Integer quality;

    /**
     * GPS 数量
     */
    private Integer gpsNumber;

    /**
     * RTK 数量
     */
    private Integer rtkNumber;

    /**
     * 相机模式
     */
    private String cameraMode;

    /**
     * 录像状态
     */
    private String recordingState;

    /**
     * 变焦倍数
     */
    private Double zoomFactor;

    /**
     * 红外变焦倍数
     */
    private Double irZoomFactor;

    /**
     * 云台俯仰轴角度
     */
    private Double gimbalPitch;

    /**
     * 云台横滚轴角度
     */
    private Double gimbalRoll;

    /**
     * 云台偏航轴角度
     */
    private Double gimbalYaw;
}
