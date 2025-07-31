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
 * 飞行记录
 *
 * @author yjh 
 * @since 2024-09-02
 */
@EqualsAndHashCode(callSuper=false)
@Data
@TableName("flight_record")
public class FlightRecord extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 飞行计划ID 对应飞行计划的唯一识别号。
	*/
	@TableField("flight_plan_id")
	private String flightPlanId;

	/**
	* 航空器ID 执行本次飞行的航空器ID。
	*/
	@TableField("aircraft_id")
	private String aircraftId;

	/**
	* 操控员ID 执行本次飞行的驾驶员ID。
	*/
	@TableField("operator_id")
	private Long operatorId;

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
	* 是否运输货物
	*/
	@TableField("is_carry_cargo")
	private Integer isCarryCargo;

	/**
	* 发货装货人
	*/
	@TableField("ship_load_person")
	private Long shipLoadPerson;

	/**
	* 收货卸货人
	*/
	@TableField("receive_unload_person")
	private Long receiveUnloadPerson;

	/**
	* 载具id
	*/
	@TableField("carrier_id")
	private String carrierId;

	/**
	* 实际飞行航线 实际飞行的路线描述或航路点序列。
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
	* 实际载货体积
	*/
	@TableField("actual_load_volume")
	private BigDecimal actualLoadVolume;

	/**
	* 实际载重
	*/
	@TableField("actual_load_weight")
	private BigDecimal actualLoadWeight;

	/**
	* 最高到达高度 单位：米，实际飞行中的最高高度。
	*/
	@TableField("max_altitude")
	private BigDecimal maxAltitude;

	/**
	* 天气状况 起飞、飞行途中及降落时的天气描述。
	*/
	@TableField("weather")
	private String weather;

	/**
	* 技术问题记录 飞行过程中遇到的技术问题或故障。
	*/
	@TableField("technical_issues")
	private String technicalIssues;

	/**
	* 飞行记录状态 0:正常完成,1:有异常,2:取消飞行
	*/
	@TableField("status")
	private Integer status;

	/**
	* 控制链路方式
	*/
	@TableField("control_link_type")
	private String controlLinkType;

	/**
	* 无人机名称
	*/
	@TableField(exist = false)
	private String aircraftName;

}