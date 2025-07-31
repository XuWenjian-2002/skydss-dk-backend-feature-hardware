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
import com.skydss.module.skydssdatacenter.flight.entity.FlightDemand;
import com.skydss.module.skydssdatacenter.flight.entity.FlightMission;
import com.skydss.module.skydssdatacenter.flight.mapper.FlightMissionMapper;
import com.skydss.module.skydssdatacenter.flight.query.FlightMissionQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightMissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行任务
 *
 * @author YLP
 * @since 2024-09-03
 */
@Service
public class FlightMissionServiceImpl extends ServiceImpl<FlightMissionMapper, FlightMission> implements IFlightMissionService {

    @Autowired
    private FlightMissionMapper flightMissionMapper;

    @Override
    public IPage<FlightMission> getFlightMissionsPage(FlightMissionQuery query) {
        IPage<FlightMission> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<FlightMission> queryWrapper = new MPJLambdaWrapper<FlightMission>()
                .selectAll(FlightMission.class)
                .like(query.getName()!=null, FlightMission::getName, query.getName())
                .like(query.getStatus()!=null, FlightMission::getStatus, query.getStatus())
                .like(query.getPriority()!=null, FlightMission::getPriority, query.getPriority())
                .like(query.getLandAirportId()!=null, FlightMission::getLandAirportId, query.getLandAirportId())
                .like(query.getTakeoffAirportId()!=null, FlightMission::getTakeoffAirportId, query.getTakeoffAirportId());
        IPage<FlightMission> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightMission getInfoById(String id) {
        FlightMission flightMission = flightMissionMapper.selectById(id);
        return flightMission;
    }

    @Override
    public int saveFlightMission(FlightMission flightMission) {
        int rows = flightMissionMapper.insert(flightMission);
        return rows;
    }

    @Override
    public int updateFlightMission(FlightMission flightMission) {
        UpdateWrapper<FlightMission> updateWrapper = new UpdateWrapper<>();
        int rows = flightMissionMapper.updateById(flightMission);
        return rows;
    }


    @Override
    public List<FlightMission> getFlightMissionsList(FlightMissionQuery query) {
        MPJLambdaWrapper<FlightMission> queryWrapper = new MPJLambdaWrapper<FlightMission>()
                .selectAll(FlightMission.class)
                .like(query.getName()!=null, FlightMission::getName, query.getName())
                .like(query.getStatus()!=null, FlightMission::getStatus, query.getStatus())
                .like(query.getPriority()!=null, FlightMission::getPriority, query.getPriority())
                .like(query.getLandAirportId()!=null, FlightMission::getLandAirportId, query.getLandAirportId())
                .like(query.getTakeoffAirportId()!=null, FlightMission::getTakeoffAirportId, query.getTakeoffAirportId());
        List<FlightMission> list = flightMissionMapper.selectList(queryWrapper);
        return list;
    }

    @Override
    public String importFlightMission(List<FlightMission> list, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (FlightMission entity : list) {
                    successNum= flightMissionMapper.insert(entity);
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