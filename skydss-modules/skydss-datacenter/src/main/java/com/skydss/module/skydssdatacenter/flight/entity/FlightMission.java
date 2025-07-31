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
 * 飞行任务
 *
 * @author YLP
 * @since 2024-09-03
 */

@Data
@TableName("flight_mission")
public class FlightMission extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	@Excel(name = "主键")
	private String id;

	/**
	* 飞行需求id
	*/
	@TableField("flight_demand_id")
	@Excel(name = "飞行需求id")
	private String flightDemandId;

	/**
	* 任务编号 需求编号,需求唯一识别号
	*/
	@TableField("mission_no")
	@Excel(name = "任务编号 需求编号,需求唯一识别号")
	private String missionNo;

	/**
	* 任务名称
	*/
	@TableField("name")
	@Excel(name = "任务名称")
	private String name;

	/**
	* 优先级 高/中/低
	*/
	@TableField("priority")
	@Excel(name = "优先级 高/中/低")
	private String priority;

	/**
	* 所属组织
	*/
	@TableField("organization_id")
	@Excel(name = "所属组织")
	private Long organizationId;

	/**
	* 审批人
	*/
	@TableField("approver")
	@Excel(name = "审批人")
	private Long approver;

	/**
	* 预计开始时间
	*/
	@TableField("estimated_start_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Excel(name = "预计开始时间")
	private Date estimatedStartTime;

	/**
	* 预计结束时间
	*/
	@TableField("estimated_end_time")
	@Excel(name = "预计结束时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date estimatedEndTime;

	/**
	* 预计载货体积
	*/
	@TableField("estimated_load_volume")
	@Excel(name = "预计载货体积")
	private BigDecimal estimatedLoadVolume;

	/**
	* 预计载重
	*/
	@TableField("estimated_load_weight")
	@Excel(name = "预计载重")
	private BigDecimal estimatedLoadWeight;

	/**
	* 起飞起降场
	*/
	@TableField("takeoff_airport_id")
	@Excel(name = "起飞起降场")
	private String takeoffAirportId;

	/**
	* 降落起降场
	*/
	@TableField("land_airport_id")
	@Excel(name = "降落起降场")
	private String landAirportId;

	/**
	* 描述
	*/
	@TableField("description")
	@Excel(name = "描述")
	private String description;

	/**
	* 任务状态 待审核、审核通过、已拒绝、已完成
	*/
	@TableField("status")
	@Excel(name = "任务状态 待审核、审核通过、已拒绝、已完成")
	private String status;

	/**
	* 审核意见
	*/
	@TableField("approval_opinion")
	@Excel(name = "审核意见")
	private String approvalOpinion;



}