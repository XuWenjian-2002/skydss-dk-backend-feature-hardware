package com.skydss.module.skydssdatacenter.flight.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.airspace.entity.AirspaceRouteEntity;
import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import com.skydss.module.skydssdatacenter.device.entity.CarrierEntity;
import com.skydss.module.skydssdatacenter.flight.entity.FlightMission;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlan;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlan;
import com.skydss.module.skydssdatacenter.flight.mapper.FlightPlanMapper;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行计划表
 *
 * @author YLP
 * @since 2024-09-03
 */
@Service
public class FlightPlanServiceImpl extends ServiceImpl<FlightPlanMapper, FlightPlan> implements IFlightPlanService {

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    @Override
    public IPage<FlightPlan> getFlightPlansPage(FlightPlanQuery query) {
        IPage<FlightPlan> page = new Page<>(query.getPage(), query.getSize());

        MPJLambdaWrapper<FlightPlan> queryWrapper = new MPJLambdaWrapper<FlightPlan>()
                .selectAll(FlightPlan.class)
                .leftJoin(AircraftModel.class, AircraftModel::getId, FlightPlan::getAircraftModelId)
                .selectAs(AircraftModel::getName, FlightPlan::getAircraftModel)
                .leftJoin(CarrierEntity.class, CarrierEntity::getId, FlightPlan::getCarrierId)
                .selectAs(CarrierEntity::getName, FlightPlan::getCarrier)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlan::getTakeoffAirportId)
                .selectAs(AirportEntity::getName, FlightPlan::getTakeoffAirport)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlan::getLandAirportId)
                .selectAs(AirportEntity::getName, FlightPlan::getLandAirport)
                .leftJoin(FlightMission.class, FlightMission::getId, FlightPlan::getFlightMissionId)
                .selectAs(FlightMission::getName, FlightPlan::getFlightMission)
                .leftJoin(AirspaceRouteEntity.class, AirspaceRouteEntity::getId, FlightPlan::getAirspaceRouteId)
                .selectAs(AirspaceRouteEntity::getType, FlightPlan::getAirspaceRoute)
                .like(query.getName()!=null, FlightPlan::getName, query.getName())
                .like(query.getCarrier()!=null, FlightPlan::getCarrier, query.getCarrier())
                .like(query.getTakeoffAirport()!=null, FlightPlan::getTakeoffAirport, query.getTakeoffAirport())
                .like(query.getLandAirport()!=null, FlightPlan::getLandAirport, query.getLandAirport())
                .like(query.getStatus()!=null, FlightPlan::getStatus, query.getStatus())
                .like(query.getPriority()!=null, FlightPlan::getPriority, query.getPriority())
                .like(query.getAircraftModel()!=null, FlightPlan::getAircraftModel, query.getAircraftModel());


        IPage<FlightPlan> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightPlan getInfoById(String id) {
        FlightPlan flightPlan = flightPlanMapper.selectById(id);
        return flightPlan;
    }

    @Override
    public int saveFlightPlan(FlightPlan flightPlan) {
        int rows = flightPlanMapper.insert(flightPlan);
        return rows;
    }

    @Override
    public int updateFlightPlan(FlightPlan flightPlan) {
        UpdateWrapper<FlightPlan> updateWrapper = new UpdateWrapper<>();
        int rows = flightPlanMapper.updateById(flightPlan);
        return rows;
    }

    @Override
    public List<FlightPlan> getFlightPlansList(FlightPlanQuery query) {
        MPJLambdaWrapper<FlightPlan> queryWrapper = new MPJLambdaWrapper<FlightPlan>()
                .selectAll(FlightPlan.class)
                .leftJoin(AircraftModel.class, AircraftModel::getId, FlightPlan::getAircraftModelId)
                .selectAs(AircraftModel::getName, FlightPlan::getAircraftModel)
                .leftJoin(CarrierEntity.class, CarrierEntity::getId, FlightPlan::getCarrierId)
                .selectAs(CarrierEntity::getName, FlightPlan::getCarrier)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlan::getTakeoffAirportId)
                .selectAs(AirportEntity::getName, FlightPlan::getTakeoffAirport)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlan::getLandAirportId)
                .selectAs(AirportEntity::getName, FlightPlan::getLandAirport)
                .leftJoin(FlightMission.class, FlightMission::getId, FlightPlan::getFlightMissionId)
                .selectAs(FlightMission::getName, FlightPlan::getFlightMission)
                .leftJoin(AirspaceRouteEntity.class, AirspaceRouteEntity::getId, FlightPlan::getAirspaceRouteId)
                .selectAs(AirspaceRouteEntity::getType, FlightPlan::getAirspaceRoute)
                .like(query.getName()!=null, FlightPlan::getName, query.getName())
                .like(query.getCarrier()!=null, FlightPlan::getCarrier, query.getCarrier())
                .like(query.getTakeoffAirport()!=null, FlightPlan::getTakeoffAirport, query.getTakeoffAirport())
                .like(query.getLandAirport()!=null, FlightPlan::getLandAirport, query.getLandAirport())
                .like(query.getStatus()!=null, FlightPlan::getStatus, query.getStatus())
                .like(query.getPriority()!=null, FlightPlan::getPriority, query.getPriority())
                .like(query.getAircraftModel()!=null, FlightPlan::getAircraftModel, query.getAircraftModel());
        return flightPlanMapper.selectList(queryWrapper);
    }

    @Override
    public String importFlightPlan(List<FlightPlan> list, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (FlightPlan entity : list) {
                    successNum= flightPlanMapper.insert(entity);
                    successNum++;
                }
            }
            successMsg.append("操作成功");
        }catch (Exception e){
            failureMsg.append("操作失败");
            throw new ServiceException(failureMsg.toString());
        }

        return successMsg.toString();
    }
}