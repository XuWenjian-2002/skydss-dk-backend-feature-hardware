package com.skydss.manage.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.manage.validation.InsertGroup;
import com.skydss.manage.validation.UpdateGroup;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.skydss.manage.common.BaseEntity;

/**
 * 飞行任务
 *
 * @author yjh 
 * @since 2024-08-19
 */
@Data
@TableName("flight_mission")
public class FlightMission extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@NotEmpty(message = "更新时id不能为空", groups = {UpdateGroup.class})
	@Null(message = "插入时id必须为空", groups = {InsertGroup.class})
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	private String id;

	/**
	* 飞行需求id
	*/
	@NotEmpty(message = "飞行需求id不能为空", groups = {InsertGroup.class, UpdateGroup.class})
	@TableField("flight_demand_id")
	private String flightDemandId;

	/**
	* 任务编号 需求编号,需求唯一识别号
	*/
	@TableField("mission_no")
	private String missionNo;

	/**
	* 任务名称
	*/
	@NotEmpty(message = "任务名称不能为空")
	@TableField("name")
	private String name;

	/**
	* 优先级 高/中/低
	*/
	@NotEmpty(message = "优先级不能为空")
	@TableField("priority")
	private String priority;

	/**
	* 所属组织
	*/
	@TableField("organization_id")
	private Long organizationId;

	/**
	* 审批人
	*/
	@TableField("approver")
	private Long approver;

	/**
	* 预计开始时间
	*/
	@NotNull(message = "预计开始时间不能为空")
	@TableField("estimated_start_time")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate estimatedStartTime;

	/**
	* 预计结束时间
	*/
	@NotNull(message = "预计结束时间不能为空")
	@TableField("estimated_end_time")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate estimatedEndTime;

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
	* 起飞起降场
	*/
	@NotEmpty(message = "起飞起降场不能为空")
	@TableField("takeoff_airport_id")
	private String takeoffAirportId;

	/**
	* 降落起降场
	*/
	@NotEmpty(message = "降落起降场不能为空")
	@TableField("land_airport_id")
	private String landAirportId;

	/**
	* 描述
	*/
	@TableField("description")
	private String description;

	/**
	* 任务状态 待审核、审核通过、已拒绝、已完成
	*/
	@TableField("status")
	private String status;

	/**
	* 审核意见
	*/
	@TableField("approval_opinion")
	private String approvalOpinion;

	@TableField(exist = false)
	private FlightDemand flightDemand;


	@TableField(exist = false)
	private Airport takeoffAirport;

	@TableField(exist = false)
	private LandAirport landAirport;

	/**
	 * 审批人姓名
	 */
	@TableField(exist = false)
	private String approverName;

}