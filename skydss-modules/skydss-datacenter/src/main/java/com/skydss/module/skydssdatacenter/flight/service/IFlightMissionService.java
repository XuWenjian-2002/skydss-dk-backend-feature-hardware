package com.skydss.module.skydssdatacenter.flight.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.flight.entity.FlightMission;
import com.skydss.module.skydssdatacenter.flight.query.FlightMissionQuery;


import java.util.List;


/**
 * 飞行任务
 *
 * @author YLP
 * @since 2024-09-03
 */
public interface IFlightMissionService extends IService<FlightMission> {

    IPage<FlightMission> getFlightMissionsPage(FlightMissionQuery query);

    List<FlightMission> getFlightMissionsList(FlightMissionQuery query);

    FlightMission getInfoById(String id);

    int saveFlightMission(FlightMission flightMission);

    int updateFlightMission(FlightMission flightMission);

    String importFlightMission(List<FlightMission> list, boolean updateSupport, String operName);

    List<SelectDTO> getSelectDTO();
}