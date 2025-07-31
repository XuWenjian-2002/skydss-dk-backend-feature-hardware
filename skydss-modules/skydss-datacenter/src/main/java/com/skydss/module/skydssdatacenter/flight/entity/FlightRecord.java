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
 * 飞行记录
 *
 * @author YLP
 * @since 2024-09-03
 */

@Data
@TableName("flight_record")
public class FlightRecord extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	@Excel(name = "主键")
	private String id;

	/**
	* 飞行计划ID 对应飞行计划的唯一识别号。
	*/
	@TableField("flight_plan_id")
	@Excel(name = "飞行计划id")
	private String flightPlanId;
	@TableField(exist = false)
	private String flightPlan;

	/**
	* 航空器ID 执行本次飞行的航空器ID。
	*/
	@TableField("aircraft_id")
	@Excel(name = "航空器id")
	private String aircraftId;
	@TableField(exist = false)
	private String aircraft;

	/**
	* 操控员ID 执行本次飞行的驾驶员ID。
	*/
	@TableField("operator_id")
	@Excel(name = "操控员id")
	private Long operatorId;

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
	* 是否运输货物
	*/
	@TableField("is_carry_cargo")
	@Excel(name = "是否运输货物")
	private Integer isCarryCargo;

	/**
	* 发货装货人
	*/
	@TableField("ship_load_person")
	@Excel(name = "发货装货人")
	private Long shipLoadPerson;

	/**
	* 收货卸货人
	*/
	@TableField("receive_unload_person")
	@Excel(name = "收货卸货人")
	private Long receiveUnloadPerson;

	/**
	* 载具id
	*/
	@TableField("carrier_id")
	@Excel(name = "载具id")
	private String carrierId;
	@TableField(exist = false)
	private String carrier;

	/**
	* 实际飞行航线 实际飞行的路线描述或航路点序列。
	*/
	@TableField("airspace_route_id")
	@Excel(name = "计划航线")
	private String airspaceRouteId;
	@TableField(exist = false)
	private String airspaceRoute;

	/**
	* 实际飞行距离 单位：公里。
	*/
	@TableField("distance_flown")
	@Excel(name = "实际飞行距离")
	private BigDecimal distanceFlown;

	/**
	* 实际飞行时长 单位：分钟。
	*/
	@TableField("duration_flown")
	@Excel(name = "实际飞行时长")
	private Integer durationFlown;

	/**
	* 实际载货体积
	*/
	@TableField("actual_load_volume")
	@Excel(name = "实际载货体积")
	private BigDecimal actualLoadVolume;

	/**
	* 实际载重
	*/
	@TableField("actual_load_weight")
	@Excel(name = "实际载重")
	private BigDecimal actualLoadWeight;

	/**
	* 最高到达高度 单位：米，实际飞行中的最高高度。
	*/
	@TableField("max_altitude")
	@Excel(name = "最高到达高度")
	private BigDecimal maxAltitude;

	/**
	* 天气状况 起飞、飞行途中及降落时的天气描述。
	*/
	@TableField("weather")
	@Excel(name = "天气状况")
	private String weather;

	/**
	* 技术问题记录 飞行过程中遇到的技术问题或故障。
	*/
	@TableField("technical_issues")
	@Excel(name = "技术问题记录")
	private String technicalIssues;

	/**
	* 飞行记录状态 0:正常完成,1:有异常,2:取消飞行
	*/
	@TableField("status")
	@Excel(name = "飞行记录状态")
	private Integer status;


	/**
	* 控制链路方式
	*/
	@TableField("control_link_type")
	@Excel(name = "控制链路方式")
	private String controlLinkType;

}