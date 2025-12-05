package com.skydss.flightservice.domain.vo;

import com.alibaba.nacos.shaded.com.google.gson.JsonObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 任务航点表，记录任务的航点信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
@Data
@TableName("dss_task_airline_point")
public class TaskAirlinePointVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 主键，唯一标识
	*/
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	* 飞行服务任务主表id，关联dss_flight_service_task表id
	*/
	@TableField("flight_service_task_id")
	private Integer flightServiceTaskId;

	/**
	* 航线id，外键关联航线表
	*/
	@TableField("airline_id")
	private Integer airlineId;

	/**
	* 航点顺序
	*/
	@TableField("sequence")
	private Integer sequence;

	/**
	* 速度，单位：米/秒，范围0~15，默认8
	*/
	@TableField("speed")
	private Float speed;

	/**
	* 动作数组
	*/
	@TableField("actions")
    private List<TypeCodeDTO> actions;

}


