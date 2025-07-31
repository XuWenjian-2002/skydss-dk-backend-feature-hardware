package com.skydss.manage.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import com.skydss.manage.common.BaseEntity;
import lombok.EqualsAndHashCode;

/**
 * 飞行计划执行表
 *
 * @author yjh 
 * @since 2024-09-02
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("flight_plan_execution")
public class FlightPlanExecution extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	/**
	* 飞行计划id
	*/
	@TableField("flight_plan_id")
	private String flightPlanId;

	/**
	* 实际开始时间
	*/
	@TableField("actual_start_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date actualStartTime;

	/**
	* 实际结束时间
	*/
	@TableField("actual_end_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date actualEndTime;

	/**
	* 发货装货人
	*/
	@TableField("ship_load_person")
	private Integer shipLoadPerson;

	/**
	* 收货卸货人
	*/
	@TableField("receive_unload_person")
	private Integer receiveUnloadPerson;

	/**
	* 是否运输货物
	*/
	@TableField("is_carry_cargo")
	private Object isCarryCargo;

	/**
	* 航空器id
	*/
	@TableField("aircraft_id")
	private String aircraftId;

	/**
	* 载具id
	*/
	@TableField("carrier_id")
	private String carrierId;

	/**
	* 实际总载货体积
	*/
	@TableField("actual_load_volume")
	private BigDecimal actualLoadVolume;

	/**
	* 实际总载重
	*/
	@TableField("actual_load_weight")
	private BigDecimal actualLoadWeight;

	/**
	* 控制链路方式
	*/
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
	* 航线
	*/
	@TableField("airspace_route_id")
	private String airspaceRouteId;

	/**
	* 实际飞行距离 单位：公里。
	*/
	@TableField("distance_flown")
	private BigDecimal distanceFlown;

	/**
	* 实际飞行时长 单位：分钟。
	*/
	@TableField("duration_flown")
	private Integer durationFlown;

	/**
	* 总架次 单位：次
	*/
	@TableField("total_times")
	private Integer totalTimes;

	/**
	* 发货装货人
	*/
	@TableField(exist = false)
	private String shipLoadPersonName;

	/**
	* 收货卸货人
	*/
	@TableField(exist = false)
	private String receiveUnloadPersonName;

	/**
	 * 载具名称
	 */
	@TableField(exist = false)
	private String carrierName;

	/**
	 * 控制链路方式名称
	 */
	@TableField(exist = false)
	private String controlLinkTypeName;

}