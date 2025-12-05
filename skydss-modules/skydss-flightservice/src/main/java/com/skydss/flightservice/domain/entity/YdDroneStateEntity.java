package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 机场无人机实时数据表
 *
 * @author yjh
 * @since 2025-11-12
 */
@Data
@TableName("yd_drone_state")
public class YdDroneStateEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ID 唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 机场编号:SN
     */
    @TableField("hangar_id")
    private String hangarId;

    /**
     * 接收数据时间（时间戳，单位：毫秒）
     */
    @TableField("receive_time")
    private Long receiveTime;

    /**
     * DRC链路的状态:"0":"未连接","1":"连接中","2":"已连接"
     */
    @TableField("drc_state")
    private Short drcState;

    /**
     * 飞行器状态:"0":"待机","1":"起飞准备","2":"起飞准备完毕","3":"手动飞行","4":"自动起飞","5":"航线飞行","6":"全景拍照","7":"智能跟随","8":"ADS-B 躲避","9":"自动返航","10":"自动降落","11":"强制降落","12":"三桨叶降落","13":"升级中","14":"未连接","15":"APAS","16":"虚拟摇杆状态","17":"指令飞行"
     */
    @TableField("mode_code")
    private Short modeCode;

    /**
     * 绝对高度
     */
    @TableField("height")
    private BigDecimal height;

    /**
     * 相对起飞点高度
     */
    @TableField("elevation")
    private BigDecimal elevation;

    /**
     * 当前位置经度
     */
    @TableField("longitude")
    private BigDecimal longitude;

    /**
     * 当前位置纬度
     */
    @TableField("latitude")
    private BigDecimal latitude;

    /**
     * 俯仰轴角度
     */
    @TableField("attitude_pitch")
    private BigDecimal attitudePitch;

    /**
     * 横滚轴角度
     */
    @TableField("attitude_roll")
    private BigDecimal attitudeRoll;

    /**
     * 偏航轴角度
     */
    @TableField("attitude_head")
    private BigDecimal attitudeHead;

    /**
     * Home 点经度
     */
    @TableField("home_longitude")
    private BigDecimal homeLongitude;

    /**
     * Home 点纬度
     */
    @TableField("home_latitude")
    private BigDecimal homeLatitude;

    /**
     * 距离 Home 点的距离
     */
    @TableField("home_distance")
    private BigDecimal homeDistance;

    /**
     * 水平速度
     */
    @TableField("horizontal_speed")
    private BigDecimal horizontalSpeed;

    /**
     * 垂直速度
     */
    @TableField("vertical_speed")
    private BigDecimal verticalSpeed;

    /**
     * 限高 20 ~ 1500
     */
    @TableField("height_limit")
    private Integer heightLimit;

    /**
     * 是否接近设定的限制高度 {"0":"未达到设定的限制高度","1":"接近设定的限制高度"}
     */
    @TableField("is_near_height_limit")
    private Short isNearHeightLimit;

    /**
     * 是否接近限飞区 {"0":"未达到限飞区","1":"接近限飞区"}
     */
    @TableField("is_near_area_limit")
    private Short isNearAreaLimit;

    /**
     * 限远距离  15 ~ 8000
     */
    @TableField("distance_limit")
    private Integer distanceLimit;

    /**
     * 限远开关 0开启 1关闭
     */
    @TableField("limit_state")
    private Short limitState;

    /**
     * 电池的总剩余电量
     */
    @TableField("capacity_percent")
    private Short capacityPercent;
}

