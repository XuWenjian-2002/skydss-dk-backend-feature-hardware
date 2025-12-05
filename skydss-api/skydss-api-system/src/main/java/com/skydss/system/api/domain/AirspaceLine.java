package com.skydss.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.skydss.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 航线
 *
 * @author yjh 
 * @since 2024-11-26
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("airspace_line")
public class AirspaceLine extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 航线名称
	*/
	@NotEmpty(message = "航线名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 航道id
	*/
	@NotEmpty(message = "航道不能为空")
	@TableField("airspace_route_id")
	private String airspaceRouteId;

	/**
	* 机型
	*/
	@NotEmpty(message = "机型不能为空")
	@TableField("aircraft_model_id")
	private String aircraftModelId;

	/**
	* 高度类型 0为海拔高度，1为相对高度
	*/
	@NotEmpty(message = "高度类型不能为空")
	@TableField("height_type_code")
	private String heightTypeCode;

	/**
	* 高度 单位：m
	*/
	@NotNull(message = "高度不能为空")
	@TableField("height")
	private Integer height;

	/**
	* 爬升类型 0为垂直爬升，1为倾斜爬升
	*/
	@TableField("climb_type_code")
	private String climbTypeCode;

	/**
	* 航线元数据
	*/
	@NotEmpty(message = "航线元数据不能为空")
	@TableField("metadata")
	private String metadata;

	/**
	* 全局航线速度 单位:米每秒(m/s)
	*/
	@TableField("global_speed")
	private Integer globalSpeed;

	/**
	* 起飞速度 单位:米每秒(m/s)
	*/
	@TableField("takeoff_speed")
	private Integer takeoffSpeed;

	/**
	* 航线长度 单位：m
	*/
	@TableField("length")
	private Integer length;

	/**
	* 预计飞行时间 单位：秒
	*/
	@TableField("estimated_flight_time")
	private Integer estimatedFlightTime;

	/**
	* 航点类型
	*/
	@TableField("point_type_code")
	private String pointTypeCode;

	/**
	* 航空器偏航角模式
	*/
	@TableField("aircraft_yaw_angle_model_code")
	private String aircraftYawAngleModelCode;

	/**
	* 航点间云台俯仰角模式
	*/
	@TableField("tilt_angle_model_code")
	private String tiltAngleModelCode;

	/**
	* 完成动作
	*/
	@TableField("finished_action_type_code")
	private String finishedActionTypeCode;

	/**
	* 状态 草稿、待审批、已审批
	*/
	@TableField("status")
	private String status;

	/**
	* 是否锁定 表示当前航线是否锁定，0为否,1为是.
	*/
	@TableField("is_locked")
	private Integer isLocked;

}