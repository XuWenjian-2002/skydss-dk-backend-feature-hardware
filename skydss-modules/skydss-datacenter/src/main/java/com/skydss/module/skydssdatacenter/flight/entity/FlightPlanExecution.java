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
 * 飞行计划执行表
 *
 * @author YLP
 * @since 2024-09-03
 */

@Data
@TableName("flight_plan_execution")
public class FlightPlanExecution extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	@Excel(name = "主键")
	private String id;

	/**
	* 飞行计划id
	*/
	@TableField("flight_plan_id")
	@Excel(name = "飞行计划id")
	private String flightPlanId;

	/**
	* 实际开始时间
	*/
	@TableField("actual_start_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "实际开始时间")
	private Date actualStartTime;

	/**
	* 实际结束时间
	*/
	@TableField("actual_end_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "实际结束时间")
	private Date actualEndTime;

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
	* 航空器id
	*/
	@TableField("aircraft_id")
	@Excel(name = "航空器id")
	private String aircraftId;

	@TableField(exist = false)
	private String aircraft;

	/**
	* 载具id
	*/
	@TableField("carrier_id")
	@Excel(name = "载具id")
	private String carrierId;

	@TableField(exist = false)
	private String carrier;

	/**
	* 实际总载货体积
	*/
	@TableField("actual_load_volume")
	@Excel(name = "实际总载货体积")
	private BigDecimal actualLoadVolume;

	/**
	* 实际总载重
	*/
	@TableField("actual_load_weight")
	@Excel(name = "实际总载重")
	private BigDecimal actualLoadWeight;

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
	* 航线
	*/
	@TableField("airspace_route_id")
	@Excel(name = "航线")
	private String airspaceRouteId;

	@TableField(exist = false)
	private String airspaceRoute;

	/**
	* 实际飞行距离 单位：公里。
	*/
	@TableField("distance_flown")
	@Excel(name = "实际飞行距离 单位：公里。")
	private BigDecimal distanceFlown;

	/**
	* 实际飞行时长 单位：分钟。
	*/
	@TableField("duration_flown")
	@Excel(name = "实际飞行时长 单位：分钟。")
	private Integer durationFlown;

	/**
	* 总架次 单位：次
	*/
	@TableField("total_times")
	@Excel(name = "总架次 单位：次")
	private Integer totalTimes;


	/**
	* 是否运输货物
	*/
	@TableField("is_carry_cargo")
	@Excel(name = "是否运输货物")
	private Integer isCarryCargo;

}