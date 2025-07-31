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
import com.skydss.module.skydssdatacenter.flight.entity.FlightPlan;
import com.skydss.module.skydssdatacenter.flight.entity.FlightRecord;
import com.skydss.module.skydssdatacenter.flight.entity.FlightRecord;
import com.skydss.module.skydssdatacenter.flight.mapper.FlightRecordMapper;
import com.skydss.module.skydssdatacenter.flight.query.FlightRecordQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行记录
 *
 * @author YLP
 * @since 2024-09-03
 */
@Service
public class FlightRecordServiceImpl extends ServiceImpl<FlightRecordMapper, FlightRecord> implements IFlightRecordService {

    @Autowired
    private FlightRecordMapper flightRecordMapper;

    @Override
    public IPage<FlightRecord> getFlightRecordsPage(FlightRecordQuery query) {
        IPage<FlightRecord> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<FlightRecord> queryWrapper = new MPJLambdaWrapper<FlightRecord>()
                .selectAll(FlightRecord.class)
                .leftJoin(CarrierEntity.class, CarrierEntity::getId, FlightRecord::getCarrierId)
                .selectAs(CarrierEntity::getName, FlightRecord::getCarrier)
                .leftJoin(FlightPlan.class, FlightPlan::getId, FlightRecord::getFlightPlanId)
                .selectAs(FlightPlan::getName, FlightRecord::getFlightPlan)
                .leftJoin(Aircraft.class, Aircraft::getId, FlightRecord::getAircraftId)
                .selectAs(Aircraft::getName, FlightRecord::getAircraft)
                .leftJoin(AirspaceRouteEntity.class, AirspaceRouteEntity::getId, FlightRecord::getAirspaceRouteId)
                .selectAs(AirspaceRouteEntity::getType, FlightRecord::getAirspaceRoute)
                .like(query.getFlightPlan()!=null, FlightPlan::getName, query.getFlightPlan())
                .like(query.getCarrier()!=null, CarrierEntity::getName, query.getCarrier())
                .like(query.getAircraft()!=null, Aircraft::getName, query.getAircraft())
                .like(query.getAirspaceRoute()!=null, AirspaceRouteEntity::getType, query.getAirspaceRoute())
                .eq(query.getStatus()!=null, FlightRecord::getStatus, query.getStatus())
                .eq(query.getIsCarryCargo()!=null, FlightRecord::getIsCarryCargo, query.getIsCarryCargo());

        IPage<FlightRecord> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightRecord getInfoById(String id) {
        FlightRecord flightRecord = flightRecordMapper.selectById(id);
        return flightRecord;
    }

    @Override
    public int saveFlightRecord(FlightRecord flightRecord) {
        int rows = flightRecordMapper.insert(flightRecord);
        return rows;
    }

    @Override
    public int updateFlightRecord(FlightRecord flightRecord) {
        UpdateWrapper<FlightRecord> updateWrapper = new UpdateWrapper<>();
        int rows = flightRecordMapper.updateById(flightRecord);
        return rows;
    }

    public FlightRecordServiceImpl() {
        super();
    }

    @Override
    public List<FlightRecord> getFlightRecordsList(FlightRecordQuery query) {
        MPJLambdaWrapper<FlightRecord> queryWrapper = new MPJLambdaWrapper<FlightRecord>()
                .selectAll(FlightRecord.class)
                .leftJoin(CarrierEntity.class, CarrierEntity::getId, FlightRecord::getCarrierId)
                .selectAs(CarrierEntity::getName, FlightRecord::getCarrier)
                .leftJoin(FlightPlan.class, FlightPlan::getId, FlightRecord::getFlightPlanId)
                .selectAs(FlightPlan::getName, FlightRecord::getFlightPlan)
                .leftJoin(Aircraft.class, Aircraft::getId, FlightRecord::getAircraftId)
                .selectAs(Aircraft::getName, FlightRecord::getAircraft)
                .leftJoin(AirspaceRouteEntity.class, AirspaceRouteEntity::getId, FlightRecord::getAirspaceRouteId)
                .selectAs(AirspaceRouteEntity::getType, FlightRecord::getAirspaceRoute)
                .like(query.getFlightPlan()!=null, FlightPlan::getName, query.getFlightPlan())
                .like(query.getCarrier()!=null, CarrierEntity::getName, query.getCarrier())
                .like(query.getAircraft()!=null, Aircraft::getName, query.getAircraft())
                .like(query.getAirspaceRoute()!=null, AirspaceRouteEntity::getType, query.getAirspaceRoute())
                .eq(query.getStatus()!=null, FlightRecord::getStatus, query.getStatus())
                .eq(query.getIsCarryCargo()!=null, FlightRecord::getIsCarryCargo, query.getIsCarryCargo());
        return flightRecordMapper.selectList(queryWrapper);
    }

    @Override
    public String importFlightRecord(List<FlightRecord> list, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (FlightRecord entity : list) {
                    successNum= flightRecordMapper.insert(entity);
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