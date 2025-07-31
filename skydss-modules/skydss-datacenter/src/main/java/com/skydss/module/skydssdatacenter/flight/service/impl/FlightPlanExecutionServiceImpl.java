package com.skydss.module.skydssdatacenter.flight.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.airspace.entity.AirspaceRouteEntity;
import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import com.skydss.module.skydssdatacenter.device.entity.CarrierEntity;
import com.skydss.module.skydssdatacenter.flight.entity.FlightMission;
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlanExecution;
import com.skydss.module.skydssdatacenter.flight.mapper.FlightPlanExecutionMapper;
import com.skydss.module.skydssdatacenter.flight.query.FlightPlanExecutionQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightPlanExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行计划执行表
 *
 * @author YLP
 * @since 2024-09-03
 */
@Service
public class FlightPlanExecutionServiceImpl extends ServiceImpl<FlightPlanExecutionMapper, FlightPlanExecution> implements IFlightPlanExecutionService {

    @Autowired
    private FlightPlanExecutionMapper flightPlanExecutionMapper;

    @Override
    public IPage<FlightPlanExecution> getFlightPlanExecutionsPage(FlightPlanExecutionQuery query) {
        IPage<FlightPlanExecution> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<FlightPlanExecution> queryWrapper = new MPJLambdaWrapper<FlightPlanExecution>()
                .selectAll(FlightPlanExecution.class)
                .leftJoin(Aircraft.class, Aircraft::getId, FlightPlanExecution::getAircraftId)
                .selectAs(Aircraft::getName, FlightPlanExecution::getAircraft)
                .leftJoin(CarrierEntity.class, CarrierEntity::getId, FlightPlanExecution::getCarrierId)
                .selectAs(CarrierEntity::getName, FlightPlanExecution::getCarrier)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlanExecution::getTakeoffAirportId)
                .selectAs(AirportEntity::getName, FlightPlanExecution::getTakeoffAirport)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlanExecution::getLandAirportId)
                .selectAs(AirportEntity::getName, FlightPlanExecution::getLandAirport)
                .leftJoin(AirspaceRouteEntity.class, AirspaceRouteEntity::getId, FlightPlanExecution::getAirspaceRouteId)
                .selectAs(AirspaceRouteEntity::getType, FlightPlanExecution::getAirspaceRoute)
                .like(query.getAircraft()!=null, FlightPlanExecution::getAircraft, query.getAircraft())
                .like(query.getCarrier()!=null, FlightPlanExecution::getCarrier, query.getCarrier())
                .like(query.getTakeoffAirport()!=null, FlightPlanExecution::getTakeoffAirport, query.getTakeoffAirport())
                .like(query.getLandAirport()!=null, FlightPlanExecution::getLandAirport, query.getLandAirport())
                .like(query.getAirspaceRoute()!=null, FlightPlanExecution::getAirspaceRoute, query.getAirspaceRoute())
                .eq(query.getIsCarryCargo()!=null, FlightPlanExecution::getIsCarryCargo, query.getIsCarryCargo());
        IPage<FlightPlanExecution> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightPlanExecution getInfoById(String id) {
        FlightPlanExecution flightPlanExecution = flightPlanExecutionMapper.selectById(id);
        return flightPlanExecution;
    }

    @Override
    public int saveFlightPlanExecution(FlightPlanExecution flightPlanExecution) {
        int rows = flightPlanExecutionMapper.insert(flightPlanExecution);
        return rows;
    }

    @Override
    public int updateFlightPlanExecution(FlightPlanExecution flightPlanExecution) {
        UpdateWrapper<FlightPlanExecution> updateWrapper = new UpdateWrapper<>();
        int rows = flightPlanExecutionMapper.updateById(flightPlanExecution);
        return rows;
    }

    @Override
    public List<FlightPlanExecution> getFlightPlanExecutionsList(FlightPlanExecutionQuery query) {
        MPJLambdaWrapper<FlightPlanExecution> queryWrapper = new MPJLambdaWrapper<FlightPlanExecution>()
                .selectAll(FlightPlanExecution.class)
                .leftJoin(Aircraft.class, Aircraft::getId, FlightPlanExecution::getAircraftId)
                .selectAs(Aircraft::getName, FlightPlanExecution::getAircraft)
                .leftJoin(CarrierEntity.class, CarrierEntity::getId, FlightPlanExecution::getCarrierId)
                .selectAs(CarrierEntity::getName, FlightPlanExecution::getCarrier)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlanExecution::getTakeoffAirportId)
                .selectAs(AirportEntity::getName, FlightPlanExecution::getTakeoffAirport)
                .leftJoin(AirportEntity.class, AirportEntity::getId, FlightPlanExecution::getLandAirportId)
                .selectAs(AirportEntity::getName, FlightPlanExecution::getLandAirport)
                .leftJoin(AirspaceRouteEntity.class, AirspaceRouteEntity::getId, FlightPlanExecution::getAirspaceRouteId)
                .selectAs(AirspaceRouteEntity::getType, FlightPlanExecution::getAirspaceRoute)
                .like(query.getAircraft()!=null, FlightPlanExecution::getAircraft, query.getAircraft())
                .like(query.getCarrier()!=null, FlightPlanExecution::getCarrier, query.getCarrier())
                .like(query.getTakeoffAirport()!=null, FlightPlanExecution::getTakeoffAirport, query.getTakeoffAirport())
                .like(query.getLandAirport()!=null, FlightPlanExecution::getLandAirport, query.getLandAirport())
                .like(query.getAirspaceRoute()!=null, FlightPlanExecution::getAirspaceRoute, query.getAirspaceRoute())
                .eq(query.getIsCarryCargo()!=null, FlightPlanExecution::getIsCarryCargo, query.getIsCarryCargo());
        return flightPlanExecutionMapper.selectList(queryWrapper);
    }

    @Override
    public String importFlightPlanExecution(List<FlightPlanExecution> list, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (FlightPlanExecution entity : list) {
                    successNum= flightPlanExecutionMapper.insert(entity);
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

    @Override
    public List<SelectDTO> getSelectDTO() {
        return List.of();
    }
}