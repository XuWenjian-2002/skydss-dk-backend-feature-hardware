package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-19
 */
@Data
@AllArgsConstructor
@Builder
@TableName("d_telemetry")
public class TelemetryEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ID	唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 云盒编号
     */
    private String boxSn;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 海拔高度(米)，误差比较大
     */
    private BigDecimal altitude;

    /**
     * 相对高度(米)，地面10米以下，为真实距地距离，大于10米时为距起飞点的相对高度
     */
    private BigDecimal ultrasonic;

    /**
     * 俯仰角
     */
    private BigDecimal pitch;

    /**
     * 横滚角
     */
    private BigDecimal roll;

    /**
     * 偏航角
     */
    private BigDecimal yaw;

    /**
     * 空速(米/秒)
     */
    private BigDecimal airspeed;

    /**
     * 地速(米/秒)
     */
    private BigDecimal velocity;

    /**
     * 载荷俯仰角
     */
    private BigDecimal ptpitch;

    /**
     * 载荷横滚角
     */
    private BigDecimal ptroll;

    /**
     * 载荷航向角
     */
    private BigDecimal ptyaw;

    /**
     * 载荷当前倍数
     */
    private BigDecimal zoomfactor;

    /**
     * 电池电量：80_60; 多个电池使用_分割
     */
    private String batteryPower;

    /**
     * 卫星计数
     */
    private Integer satelliteCount;

    /**
     * 任务编号
     */
    private Long taskId;

    /**
     * rtk经度
     */
    private BigDecimal rtkLongitude;

    /**
     * rtk纬度
     */
    private BigDecimal rtkLatitude;

    /**
     * rtk海拔高度(米)
     */
    private BigDecimal rtkAltitude;

    /**
     * rtk状态(值为50时，rtk的经纬度及海拔高度值可用)
     */
    private Integer rtkPositionInfo;

    /**
     * 当前架次飞行时长(秒)
     */
    private Integer airFlyTimes;

    /**
     * 当前架次飞行实际距离(米)
     */
    private BigDecimal airFlyDistance;

    /**
     * 无人机编号
     */
    private String uavSn;

    /**
     * 无人机型号
     */
    private String uavModel;

    /**
     * 距降落点水平直线距离(米)
     */
    private BigDecimal homeRange;

    /**
     * 飞行模式
     */
    private Integer flightMode;

    /**
     * 距目标点实际距离(米)
     */
    private BigDecimal targetDistance;

    /**
     * 飞行模式
     */
    private Integer predictFlyTime;

    /**
     * 本架次最大相对高度值
     */
    private BigDecimal ultrasonicMax;

    /**
     * 本架次最小相对高度值
     */
    private BigDecimal ultrasonicMin;

    /**
     * 响应时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
