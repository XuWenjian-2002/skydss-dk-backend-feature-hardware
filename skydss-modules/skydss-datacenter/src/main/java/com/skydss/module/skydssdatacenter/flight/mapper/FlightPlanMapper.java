package com.skydss.module.skydssdatacenter.flight.mapper;


import com.github.yulichang.base.MPJBaseMapper;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlan;
import org.apache.ibatis.annotations.Mapper;

/**
* 飞行计划表
*
* @author YLP
* @since 2024-09-03
*/
@Mapper
public interface FlightPlanMapper extends MPJBaseMapper<FlightPlan> {
	
}