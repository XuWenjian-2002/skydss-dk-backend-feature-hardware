package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.manage.entity.Carrier;
import com.skydss.manage.entity.ControlLinkType;
import com.skydss.manage.entity.FlightPlanExecution;
import com.skydss.manage.entity.UnloadPerson;
import com.skydss.manage.query.FlightPlanExecutionQuery;
import com.skydss.manage.mapper.FlightPlanExecutionMapper;
import com.skydss.manage.service.IFlightPlanExecutionService;
import com.skydss.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 飞行计划执行表
 *
 * @author yjh 
 * @since 2024-09-02
 */
@Service
public class FlightPlanExecutionServiceImpl extends ServiceImpl<FlightPlanExecutionMapper, FlightPlanExecution> implements IFlightPlanExecutionService {

    @Autowired
    private FlightPlanExecutionMapper flightPlanExecutionMapper;

    @Override
    public IPage<FlightPlanExecution> getFlightPlanExecutionsPage(FlightPlanExecutionQuery query) {
        IPage<FlightPlanExecution> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<FlightPlanExecution> queryWrapper = new LambdaQueryWrapper<>();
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
    public FlightPlanExecution getInfoByPlanId(String flightPlanId) {

        MPJLambdaWrapper<FlightPlanExecution> mpjBaseJoin = new MPJLambdaWrapper<FlightPlanExecution>()
                .selectAll(FlightPlanExecution.class)
                .selectAs(SysUser::getUserName, FlightPlanExecution::getShipLoadPersonName)
                .leftJoin(SysUser.class, SysUser::getUserId, FlightPlanExecution::getShipLoadPerson)
                .selectAs(UnloadPerson::getUserName, FlightPlanExecution::getReceiveUnloadPersonName)
                .leftJoin(UnloadPerson.class, UnloadPerson::getUserId, FlightPlanExecution::getReceiveUnloadPerson)
                .selectAs(Carrier::getName, FlightPlanExecution::getCarrierName)
                .leftJoin(Carrier.class, Carrier::getId, FlightPlanExecution::getCarrierId)
                .selectAs(ControlLinkType::getName, FlightPlanExecution::getControlLinkTypeName)
                .leftJoin(ControlLinkType.class, ControlLinkType::getId, FlightPlanExecution::getControlLinkTypeId)
                .eq(FlightPlanExecution::getFlightPlanId, flightPlanId);
        FlightPlanExecution flightPlanExecution = flightPlanExecutionMapper.selectOne(mpjBaseJoin);
        return flightPlanExecution;

    }

}