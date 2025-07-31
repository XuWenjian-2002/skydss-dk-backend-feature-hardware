package com.skydss.module.skydssdatacenter.flight.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.flight.entity.FlightDemand;
import com.skydss.module.skydssdatacenter.flight.query.FlightDemandQuery;


import java.util.List;

/**
 * 飞行需求表
 *
 * @author YLP
 * @since 2024-09-03
 */
public interface IFlightDemandService extends IService<FlightDemand> {

    IPage<FlightDemand> getFlightDemandsPage(FlightDemandQuery query);

    List<FlightDemand> getFlightDemandsList(FlightDemandQuery query);

    FlightDemand getInfoById(String id);

    int saveFlightDemand(FlightDemand flightDemand);

    int updateFlightDemand(FlightDemand flightDemand);

    String importFlightDemand(List<FlightDemand> list, boolean updateSupport, String operName);

    List<SelectDTO> getSelectDTO();
}