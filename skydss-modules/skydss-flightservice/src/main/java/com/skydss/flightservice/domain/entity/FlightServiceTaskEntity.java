package com.skydss.flightservice.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞行服务任务主表
 *
 * @author yjh 
 * @since 2025-07-04
 */

@Data
@TableName("dss_flight_service_task")
public class FlightServiceTaskEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	* 飞行服务名称
	*/
	@TableField("name")
	private String name;

	/**
	* 任务模块，1=巡检模块，2=物流模块
	*/
	@TableField("task_module")
	private Integer taskModule;

	/**
	* 任务模版id，关联任务模板id
	*/
	@TableField("temp_id")
	private Integer tempId;

	/**
	* 航线id，关联航线表id
	*/
	@TableField("airline_id")
	private Integer airlineId;

	/**
	* 无人机id，执行该任务的无人机id
	*/
	@TableField("drone_id")
	private Integer droneId;

	/**
	* 多频任务的周几，用逗号分隔，如1,3,5代表周一、三、五；1=周一，7=周日
	*/
	@TableField("week_days")
	private String weekDays;

	/**
	* 多频任务的每月几号，用逗号分隔，如1,3,5代表1号、3号、5号
	*/
	@TableField("month_days")
	private String monthDays;

	/**
	* 多频任务的每日时间点，用逗号分隔，如13:00,15:00
	*/
	@TableField("time_points")
	private String timePoints;

	/**
	* 执行策略，2=单次定时，3=重复定时（填），4重复定时（周），5=重复定时（月）
	*/
	@TableField("execution_policy")
	private Integer executionPolicy;

	/**
	* 监督员id
	*/
	@TableField("supervisor_id")
	private Integer supervisorId;

	/**
	* 审批状态，1=草稿、2=待审批、3=已审批
	*/
	@TableField("approve_status")
	private Integer approveStatus;

	/**
	* 创建时间，记录飞行服务创建的时间
	*/
	@TableField("create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	* 创建者，执行创建的用户id
	*/
	@TableField("create_by")
	private Long createBy;

	/**
	* 更新时间，记录飞行服务更新操作发生的时间
	*/
	@TableField("update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updateTime;

	/**
	* 更新者，执行最后更新操作的用户id
	*/
	@TableField("update_by")
	private Long updateBy;

}