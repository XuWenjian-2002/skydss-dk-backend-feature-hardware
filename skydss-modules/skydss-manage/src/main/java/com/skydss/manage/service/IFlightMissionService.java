package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.FlightMissionQuery;
import com.skydss.manage.entity.FlightMission;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 飞行任务
 *
 * @author yjh 
 * @since 2024-08-19
 */
public interface IFlightMissionService extends IService<FlightMission> {

    IPage<FlightMission> getFlightMissionsPage(FlightMissionQuery query);

    FlightMission getInfoById(String id);

    int saveFlightMission(FlightMission flightMission);

    int updateFlightMission(FlightMission flightMission);

    int approveFlightMission(FlightMission flightMission);

    /**
     * 获取未创建计划的任务列表
     *
     * @return 任务列表
     */
    List<FlightMission> getUnplannedMissions();
}