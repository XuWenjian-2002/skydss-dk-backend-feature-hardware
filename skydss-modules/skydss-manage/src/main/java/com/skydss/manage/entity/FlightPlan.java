package com.skydss.manage.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.skydss.manage.common.BaseEntity;
import lombok.EqualsAndHashCode;

/**
 * 飞行计划
 *
 * @author yjh
 * @since 2024-08-26
 */
@EqualsAndHashCode(callSuper = false)
@Data
@TableName("flight_plan")
public class FlightPlan extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	/**
	 * 飞行任务id
	 */
	@NotEmpty(message = "飞行任务id不能为空")
	@TableField("flight_mission_id")
	private String flightMissionId;

	/**
	 * 计划编号,计划唯一识别号
	 */
	@TableField("plan_no")
	private String planNo;

	/**
	 * 计划名称
	 */
	@NotEmpty(message = "计划名称不能为空")
	@TableField("name")
	private String name;

	/**
	 * 优先级 高/中/低
	 */
	@NotEmpty(message = "优先级不能为空")
	@TableField("priority")
	private String priority;

	/**
	 * 预计开始时间
	 */
	@NotNull(message = "预计开始时间不能为空")
	@TableField("estimated_start_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date estimatedStartTime;

	/**
	 * 预计结束时间
	 */
	@NotNull(message = "预计结束时间不能为空")
	@TableField("estimated_end_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date estimatedEndTime;

	/**
	 * 发货装货人
	 */
	@NotNull(message = "发货装货人不能为空")
	@TableField("ship_load_person")
	private Integer shipLoadPerson;

	/**
	 * 收货卸货人
	 */
	@NotNull(message = "收货卸货人不能为空")
	@TableField("receive_unload_person")
	private Integer receiveUnloadPerson;

	/**
	 * 审核员
	 */
	@NotNull(message = "审核员不能为空")
	@TableField("auditor")
	private Integer auditor;

	/**
	 * 是否运输货物
	 */
	@NotNull(message = "是否运输货物不能为空")
	@TableField("is_carry_cargo")
	private Integer isCarryCargo;

	/**
	 * 航空器机型
	 */
	@NotEmpty(message = "航空器机型不能为空")
	@TableField("aircraft_model_id")
	private String aircraftModelId;

	/**
	 * 载具
	 */
	@NotEmpty(message = "载具不能为空")
	@TableField("carrier_id")
	private String carrierId;

	/**
	 * 预计载货体积
	 */
	@TableField("estimated_load_volume")
	private BigDecimal estimatedLoadVolume;

	/**
	 * 预计载重
	 */
	@TableField("estimated_load_weight")
	private BigDecimal estimatedLoadWeight;

	/**
	 * 控制链路方式
	 */
//	@NotEmpty(message = "控制链路方式不能为空")
	@TableField("control_link_type_id")
	private String controlLinkTypeId;

	/**
	 * 起飞起降场
	 */
	@TableField("takeoff_airport_id")
	private String takeoffAirportId;

	/**
	 * 降落起降场
	 */
	@TableField("land_airport_id")
	private String landAirportId;

	/**
	 * 计划航线
	 */
//	@NotEmpty(message = "计划航线不能为空")
//	@TableField("airspace_route_id")
	private String airspaceRouteId;

	/**
	 * 计划状态 0待审核、1已审核、2已拒绝、3已完成 4 配送中
	 */
	@TableField("status")
	private String status;

	/**
	 * 审核意见
	 */
	@TableField("approval_opinion")
	private String approvalOpinion;

	/**
	 * 备注
	 */
	@TableField("note")
	private String note;

	/**
	 * 飞行任务名称
	 */
	@TableField(exist = false)
	private String flightMissionName;

	@TableField(exist = false)
	private FlightMission flightMission;

	@TableField(exist = false)
	private FlightDemand flightDemand;

	@TableField(exist = false)
	private List<Cargo> cargos = new ArrayList<>();

	/**
	 * 机型
	 */
	@TableField(exist = false)
	private AircraftModel aircraftModel;

	@TableField(exist = false)
	private ControlLinkType controlLinkType;

	/**
	 * 控制链路方式名称
	 */
	@TableField(exist = false)
	private String controlLinkTypeName;

	/**
	 * 发货装货人姓名
	 */
	@TableField(exist = false)
	private String shipLoadPersonName;

	/**
	 * 收货卸货人姓名
	 */
	@TableField(exist = false)
	private String receiveUnloadPersonName;

	/**
	 * 载具名称
	 */
	@TableField(exist = false)
	private String carrierName;

}