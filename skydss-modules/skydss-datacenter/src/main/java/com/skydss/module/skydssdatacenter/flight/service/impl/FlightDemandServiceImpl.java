package com.skydss.module.skydssdatacenter.flight.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.flight.entity.FlightDemand;
import com.skydss.module.skydssdatacenter.flight.mapper.FlightDemandMapper;
import com.skydss.module.skydssdatacenter.flight.query.FlightDemandQuery;
import com.skydss.module.skydssdatacenter.flight.service.IFlightDemandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 飞行需求表
 *
 * @author YLP
 * @since 2024-09-03
 */
@Service
public class FlightDemandServiceImpl extends ServiceImpl<FlightDemandMapper, FlightDemand> implements IFlightDemandService {

    @Autowired
    private FlightDemandMapper flightDemandMapper;

    @Override
    public IPage<FlightDemand> getFlightDemandsPage(FlightDemandQuery query) {
        IPage<FlightDemand> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<FlightDemand> queryWrapper = new MPJLambdaWrapper<FlightDemand>()
                .selectAll(FlightDemand.class)
                .like(query.getName() != null, FlightDemand::getName, query.getName())
                .like(query.getOrganizationId() != null, FlightDemand::getOrganizationId, query.getOrganizationId())
                .like(query.getShippingAddress() != null, FlightDemand::getShippingAddress, query.getShippingAddress())
                .like(query.getUserId() != null, FlightDemand::getUserId, query.getUserId())
                .like(query.getStatus() != null, FlightDemand::getStatus, query.getStatus())
                .like(query.getReceivingAddress()!= null, FlightDemand::getReceivingAddress, query.getReceivingAddress());
        IPage<FlightDemand> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightDemand getInfoById(String id) {
        FlightDemand flightDemand = flightDemandMapper.selectById(id);
        return flightDemand;
    }

    @Override
    public int saveFlightDemand(FlightDemand flightDemand) {
        int rows = flightDemandMapper.insert(flightDemand);
        return rows;
    }

    @Override
    public int updateFlightDemand(FlightDemand flightDemand) {
        UpdateWrapper<FlightDemand> updateWrapper = new UpdateWrapper<>();
        int rows = flightDemandMapper.updateById(flightDemand);
        return rows;
    }


    @Override
    public List<FlightDemand> getFlightDemandsList(FlightDemandQuery query) {
        MPJLambdaWrapper<FlightDemand> queryWrapper = new MPJLambdaWrapper<FlightDemand>()
                .selectAll(FlightDemand.class)
                .like(query.getName() != null, FlightDemand::getName, query.getName())
                .like(query.getOrganizationId() != null, FlightDemand::getOrganizationId, query.getOrganizationId())
                .like(query.getShippingAddress() != null, FlightDemand::getShippingAddress, query.getShippingAddress())
                .like(query.getUserId() != null, FlightDemand::getUserId, query.getUserId())
                .like(query.getStatus() != null, FlightDemand::getStatus, query.getStatus())
                .like(query.getReceivingAddress()!= null, FlightDemand::getReceivingAddress, query.getReceivingAddress());
        List<FlightDemand> list = flightDemandMapper.selectList(queryWrapper);
        return list;
    }

    @Override
    public String importFlightDemand(List<FlightDemand> list, boolean updateSupport, String operName) {

        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (FlightDemand entity : list) {
                    successNum= flightDemandMapper.insert(entity);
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