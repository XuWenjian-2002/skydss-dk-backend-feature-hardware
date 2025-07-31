package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.FlightPlanExecutionQuery;
import com.skydss.manage.entity.FlightPlanExecution;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 飞行计划执行表
 *
 * @author yjh 
 * @since 2024-09-02
 */
public interface IFlightPlanExecutionService extends IService<FlightPlanExecution> {

    IPage<FlightPlanExecution> getFlightPlanExecutionsPage(FlightPlanExecutionQuery query);

    FlightPlanExecution getInfoById(String id);

    int saveFlightPlanExecution(FlightPlanExecution flightPlanExecution);

    int updateFlightPlanExecution(FlightPlanExecution flightPlanExecution);

    FlightPlanExecution getInfoByPlanId(String flightPlanId);
}