package com.skydss.module.skydssdatacenter.flight.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlanExecution;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanExecutionQuery;


import java.util.List;

/**
 * 飞行计划执行表
 *
 * @author YLP
 * @since 2024-09-03
 */
public interface IFlightPlanExecutionService extends IService<FlightPlanExecution> {

    IPage<FlightPlanExecution> getFlightPlanExecutionsPage(FlightPlanExecutionQuery query);

    List<FlightPlanExecution> getFlightPlanExecutionsList(FlightPlanExecutionQuery query);

    FlightPlanExecution getInfoById(String id);

    int saveFlightPlanExecution(FlightPlanExecution flightPlanExecution);

    int updateFlightPlanExecution(FlightPlanExecution flightPlanExecution);

    String importFlightPlanExecution(List<FlightPlanExecution> list, boolean updateSupport, String operName);

    List<SelectDTO> getSelectDTO();

}