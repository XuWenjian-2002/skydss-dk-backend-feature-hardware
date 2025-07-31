package com.skydss.module.skydssdatacenter.flight.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.common.core.annotation.Excel;
import com.skydss.module.skydssdatacenter.utils.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 飞行计划表
 *
 * @author YLP
 * @since 2024-09-03
 */

@Data
@TableName("flight_plan")
public class FlightPlan extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	@Excel(name = "主键")
	private String id;

	/**
	* 飞行任务id
	*/
	@TableField("flight_mission_id")
	@Excel(name = "飞行任务id")
	private String flightMissionId;

	@TableField(exist = false)
	private String flightMission;

	/**
	* 计划编号,计划唯一识别号
	*/
	@TableField("mission_no")
	@Excel(name = "计划编号,计划唯一识别号")
	private String missionNo;

	/**
	* 计划名称
	*/
	@TableField("name")
	@Excel(name = "计划名称")
	private String name;

	/**
	* 优先级 高/中/低
	*/
	@TableField("priority")
	@Excel(name = "优先级 高/中/低")
	private String priority;

	/**
	* 预计开始时间
	*/
	@TableField("estimated_start_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "预计开始时间")
	private Date estimatedStartTime;

	/**
	* 发货装货人
	*/
	@TableField("ship_load_person")
	@Excel(name = "发货装货人")
	private Integer shipLoadPerson;

	/**
	* 收货卸货人
	*/
	@TableField("receive_unload_person")
	@Excel(name = "收货卸货人")
	private Integer receiveUnloadPerson;

	/**
	* 审核员
	*/
	@TableField("auditor")
	@Excel(name = "审核员")
	private Integer auditor;

	/**
	* 是否运输货物
	*/
	@TableField("is_carry_cargo")
	@Excel(name = "是否运输货物")
	private Integer isCarryCargo;

	/**
	* 航空器机型
	*/
	@TableField("aircraft_model_id")
	@Excel(name = "航空器机型")
	private String aircraftModelId;

	@TableField(exist = false)
	private String aircraftModel;

	/**
	* 载具
	*/
	@TableField("carrier_id")
	@Excel(name = "载具")
	private String carrierId;

	@TableField(exist = false)
	private String carrier;

	/**
	* 预计载货体积
	*/
	@TableField("estimated_load_volume")
	@Excel(name = "预计载货体积")
	private BigDecimal estimatedLoadVolume;

	/**
	* 预计载重
	*/
	@Excel(name = "预计载重")
	@TableField("estimated_load_weight")
	private BigDecimal estimatedLoadWeight;

	/**
	* 控制链路方式
	*/
	@TableField("control_link_type_id")
	@Excel(name = "控制链路方式")
	private String controlLinkTypeId;

	/**
	* 起飞起降场
	*/
	@TableField("takeoff_airport_id")
	@Excel(name = "起飞起降场")
	private String takeoffAirportId;

	@TableField(exist = false)
	private String takeoffAirport;

	/**
	* 降落起降场
	*/
	@TableField("land_airport_id")
	@Excel(name = "降落起降场")
	private String landAirportId;

	@TableField(exist = false)
	private String landAirport;

	/**
	* 计划航线
	*/
	@TableField("airspace_route_id")
	@Excel(name = "计划航线")
	private String airspaceRouteId;

	@TableField(exist = false)
	private String airspaceRoute;

	/**
	* 计划状态 0待审核、1已审核、2已拒绝、3已完成 4 配送中
	*/
	@TableField("status")
	@Excel(name = "计划状态 0待审核、1已审核、2已拒绝、3已完成 4 配送中")
	private String status;

	/**
	* 审核意见
	*/
	@TableField("approval_opinion")
	@Excel(name = "审核意见")
	private String approvalOpinion;

	/**
	* 备注
	*/
	@TableField("note")
	@Excel(name = "备注")
	private String note;



	/**
	* 预计结束时间
	*/
	@TableField("estimated_end_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "预计结束时间")
	private Date estimatedEndTime;

}