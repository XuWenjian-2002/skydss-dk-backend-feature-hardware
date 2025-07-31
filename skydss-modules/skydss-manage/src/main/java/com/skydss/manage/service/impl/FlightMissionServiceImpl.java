package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.manage.entity.Cargo;
import com.skydss.manage.common.CodeGeneratorService;
import com.skydss.manage.entity.Airport;
import com.skydss.manage.entity.LandAirport;
import com.skydss.manage.enums.MissionApprovalStatus;
import com.skydss.manage.entity.FlightDemand;
import com.skydss.manage.entity.FlightMission;
import com.skydss.manage.entity.FlightPlan;
import com.skydss.manage.mapper.SysUserMapper;
import com.skydss.manage.query.FlightMissionQuery;
import com.skydss.manage.mapper.FlightMissionMapper;
import com.skydss.manage.service.IFlightDemandService;
import com.skydss.manage.service.IFlightMissionService;
import com.skydss.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 飞行任务
 *
 * @author yjh 
 * @since 2024-08-19
 */
@Service
public class FlightMissionServiceImpl extends ServiceImpl<FlightMissionMapper, FlightMission> implements IFlightMissionService {

    @Autowired
    private FlightMissionMapper flightMissionMapper;

    @Autowired
    private IFlightDemandService flightDemandService;

    @Autowired
    private CodeGeneratorService codeGeneratorService;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public IPage<FlightMission> getFlightMissionsPage(FlightMissionQuery query) {
        IPage<FlightMission> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<FlightMission> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(query.getName())) {
            queryWrapper.like(FlightMission::getName, query.getName());
        }
        IPage<FlightMission> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public FlightMission getInfoById(String id) {

        MPJLambdaWrapper<FlightMission> mpjBaseJoin = new MPJLambdaWrapper<FlightMission>()
                .selectAll(FlightMission.class)
//                .selectAssociation(FlightDemand.class, FlightMission::getFlightDemand)
//                .leftJoin(FlightDemand.class, FlightDemand::getId, FlightMission::getFlightDemandId)
                .selectAssociation(Airport.class, FlightMission::getTakeoffAirport)
                .leftJoin(Airport.class, Airport::getId, FlightMission::getTakeoffAirportId)
                .selectAssociation(LandAirport.class, FlightMission::getLandAirport)
                .leftJoin(LandAirport.class, LandAirport::getId, FlightMission::getLandAirportId)
                .selectAs(SysUser::getUserName, FlightMission::getApproverName)
                .leftJoin(SysUser.class, SysUser::getUserId, FlightMission::getApprover)
                .eq(FlightMission::getId, id);

        FlightMission flightMission = flightMissionMapper.selectJoinOne(FlightMission.class, mpjBaseJoin);

        /*Long approver = flightMission.getApprover();
        if (approver != null) {
            flightMission.setApproverName(userService.selectUserById(approver).getUserName());
        }*/

//        FlightMission flightMission = flightMissionMapper.selectById(id);

        if (flightMission != null) {
            FlightDemand flightDemand = flightDemandService.getInfoById(flightMission.getFlightDemandId());
            flightMission.setFlightDemand(flightDemand);
        }
        return flightMission;
    }

    @Override
    public int saveFlightMission(FlightMission flightMission) {
        FlightDemand flightDemand = flightDemandService.getInfoById(flightMission.getFlightDemandId());

        List<Cargo> cargos = flightDemand.getCargos();
        /*BigDecimal totalWeight = cargos.stream()
                .map(cargo -> cargo.getWeight().multiply(BigDecimal.valueOf(cargo.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);*/
        BigDecimal totalWeight = BigDecimal.ZERO;
        for (Cargo cargo : cargos) {
            BigDecimal weight = cargo.getWeight();
            int quantity = cargo.getQuantity();
            totalWeight = totalWeight.add(weight.multiply(BigDecimal.valueOf(quantity)));
        }
        flightMission.setEstimatedLoadWeight(totalWeight);

        flightMission.setStatus(MissionApprovalStatus.PENDING.getCode());
        flightMission.setMissionNo(codeGeneratorService.generateTaskNo());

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
    public int approveFlightMission(FlightMission flightMission) {

        return 0;
    }

    @Override
    public List<FlightMission> getUnplannedMissions() {
        MPJLambdaWrapper<FlightMission> mpjBaseJoin = new MPJLambdaWrapper<FlightMission>()
                .selectAll(FlightMission.class)
                .leftJoin(FlightPlan.class, FlightPlan::getFlightMissionId, FlightMission::getId)
                .eq(FlightMission::getStatus, MissionApprovalStatus.APPROVED.getCode())
                .isNull(FlightPlan::getId);
        List<FlightMission> flightMissions = flightMissionMapper.selectJoinList(FlightMission.class, mpjBaseJoin);
        return flightMissions;
    }

}