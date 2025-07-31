package com.skydss.flightservice.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务执行计划，发布时写入，记录任务的执行计划信息
 *
 * @author yjh 
 * @since 2025-07-04
 */

@Data
@TableName("dss_task_execution_plan")
public class TaskExecutionPlanEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键，唯一标识
	*/
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	* 飞行服务任务主表id，关联dss_flight_service_task表id
	*/
	@TableField("task_id")
	private Integer taskId;

	/**
	* 计划执行时间，如2025-07-01 09:30:00
	*/
	@TableField("plan_exec_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime planExecTime;

	/**
	* 预计执行时长，单位：min
	*/
	@TableField("estimate_exec_duration")
	private Long estimateExecDuration;

	/**
	* 执行状态，-1=任务异常、0=未执行、1=已完成、2=未通过审批、3=已取消、4=自动返航、5=手动返航
	*/
	@TableField("status")
	private Integer status;

	/**
	* 实际开始时间，如2025-07-01 09:30:00
	*/
	@TableField("actual_exec_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime actualExecTime;

	/**
	* 实际结束时间，如2025-07-01 09:30:00
	*/
	@TableField("actual_end_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime actualEndTime;

	/**
	* 未执行原因
	*/
	@TableField("non_exec_reason")
	private String nonExecReason;

	/**
	* 创建时间
	*/
	@TableField("create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	* 更新时间
	*/
	@TableField("update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

}