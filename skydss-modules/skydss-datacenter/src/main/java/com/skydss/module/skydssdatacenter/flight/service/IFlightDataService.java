package com.skydss.module.skydssdatacenter.flight.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;

import com.skydss.module.skydssdatacenter.flight.entity.FlightData;
import com.skydss.module.skydssdatacenter.flight.query.FlightDataQuery;


import java.util.List;

/**
 * 飞行数据表
 *
 * @author YLP
 * @since 2024-09-03
 */
public interface IFlightDataService extends IService<FlightData> {

    IPage<FlightData> getFlightDatasPage(FlightDataQuery query);

    List<FlightData> getFlightDatasList(FlightDataQuery query);

    FlightData getInfoById(String id);

    int saveFlightData(FlightData flightData);

    int updateFlightData(FlightData flightData);

    String importFlightData(List<FlightData> list, boolean updateSupport, String operName);

    List<SelectDTO> getSelectDTO();
}