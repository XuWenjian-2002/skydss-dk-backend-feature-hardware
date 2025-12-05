package com.skydss.module.skydssactiviti.flightmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 飞行活动申请表航空器表关联表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-18
 */

@Data
@TableName("flight_plan_apply_aircraft")
public class FlightPlanApplyAircraft implements Serializable {

	private static final long serialVersionUID = 1L;
	@TableId(value = "id", type = IdType.ASSIGN_UUID)
	@TableField("id")
	private String id;

	@TableField("flight_plan_apply_id")
	private String flightPlanApplyId;

	@TableField("aircraft_id")
	private String aircraftId;

}