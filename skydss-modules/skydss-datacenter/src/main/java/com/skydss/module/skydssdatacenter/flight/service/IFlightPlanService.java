package com.skydss.module.skydssdatacenter.flight.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlan;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanQuery;


import java.util.List;

/**
 * 飞行计划表
 *
 * @author YLP
 * @since 2024-09-03
 */
public interface IFlightPlanService extends IService<FlightPlan> {

    IPage<FlightPlan> getFlightPlansPage(FlightPlanQuery query);

    List<FlightPlan> getFlightPlansList(FlightPlanQuery query);

    FlightPlan getInfoById(String id);

    int saveFlightPlan(FlightPlan flightPlan);

    int updateFlightPlan(FlightPlan flightPlan);

    String importFlightPlan(List<FlightPlan> list, boolean updateSupport, String operName);
}