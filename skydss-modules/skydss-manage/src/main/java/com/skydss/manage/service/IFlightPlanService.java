package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.FlightPlanQuery;
import com.skydss.manage.entity.FlightPlan;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 飞行计划
 *
 * @author yjh 
 * @since 2024-08-26
 */
public interface IFlightPlanService extends IService<FlightPlan> {

    IPage<FlightPlan> getFlightPlansPage(FlightPlanQuery query);

    FlightPlan getInfoById(String id);

    int saveFlightPlan(FlightPlan flightPlan);

    int updateFlightPlan(FlightPlan flightPlan);

    Map<String, Object> getSummaryByPlanId(String flightPlanId);

    List<FlightPlan> getFlightPlansByTimeRange(FlightPlanQuery query);
}