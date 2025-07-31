package com.skydss.module.skydssactiviti.flightmanage.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.module.skydssactiviti.flightmanage.entity.AircraftOperator;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import com.skydss.module.skydssactiviti.utils.BaseEntity;
import com.skydss.system.api.domain.Aircraft;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 飞行活动申请表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-14
 */

@Data
public class FlightPlanApplyDTO implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 主键
	*/
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	private FlightPlanApply flightPlanApply;

	private List<Aircraft> aircrafts;

	private List<AircraftOperator> aircraftOperators;



}