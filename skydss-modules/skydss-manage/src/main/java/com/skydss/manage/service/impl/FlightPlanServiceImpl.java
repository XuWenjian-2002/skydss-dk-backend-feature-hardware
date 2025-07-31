package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.manage.common.CodeGeneratorService;
import com.skydss.manage.entity.*;
import com.skydss.manage.enums.PlanApprovalStatus;
import com.skydss.manage.mapper.FlightMissionMapper;
import com.skydss.manage.mapper.FlightPlanMapper;
import com.skydss.manage.mapper.SysUserMapper;
import com.skydss.manage.query.FlightPlanQuery;
import com.skydss.manage.service.IFlightPlanExecutionService;
import com.skydss.manage.service.IFlightPlanService;
import com.skydss.manage.service.IFlightRecordService;
import com.skydss.manage.utils.DateUtils;
import com.skydss.manage.vo.FlightSummaryVo;
import com.skydss.manage.vo.FlightSummaryVsVo;
import com.skydss.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 飞行计划
 *
 * @author yjh 
 * @since 2024-08-26
 */
@Service
public class FlightPlanServiceImpl extends ServiceImpl<FlightPlanMapper, FlightPlan> implements IFlightPlanService {

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    @Autowired
    private FlightMissionMapper flightMissionMapper;

    @Autowired
    private IFlightPlanExecutionService flightPlanExecutionService;

    @Autowired
    private IFlightRecordService flightRecordService;

    @Autowired
    private CodeGeneratorService codeGeneratorService;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public IPage<FlightPlan> getFlightPlansPage(FlightPlanQuery query) {
        IPage<FlightPlan> page = new Page<>(query.getPage(), query.getSize());
//        LambdaQueryWrapper<FlightPlan> queryWrapper = new LambdaQueryWrapper<>();
//        IPage<FlightPlan> page1 = this.page(page, queryWrapper);
        MPJLambdaWrapper<FlightPlan> mpjBaseJoin = new MPJLambdaWrapper<FlightPlan>()
                .selectAll(FlightPlan.class)
                .selectAs(FlightMission::getName, FlightPlan::getFlightMissionName)
                .leftJoin(FlightMission.class, FlightMission::getId, FlightPlan::getFlightMissionId);
        if (StringUtils.isNotBlank(query.getName())) {
            mpjBaseJoin.like(FlightPlan::getName, query.getName());
        }

        IPage<FlightPlan> flightPlanIPage = flightPlanMapper.selectJoinPage(page, FlightPlan.class, mpjBaseJoin);
        return flightPlanIPage;
    }

    @Override
    public FlightPlan getInfoById(String id) {
        MPJLambdaWrapper<FlightPlan> mpjBaseJoin = new MPJLambdaWrapper<FlightPlan>()
                .selectAll(FlightPlan.class)
                .selectAssociation(FlightDemand.class, FlightPlan::getFlightDemand)
                .selectAssociation(FlightMission.class, FlightPlan::getFlightMission)
                .selectCollection(Cargo.class, FlightPlan::getCargos)
                .selectAssociation(AircraftModel.class, FlightPlan::getAircraftModel)
                .selectAssociation(ControlLinkType.class, FlightPlan::getControlLinkType)
                .leftJoin(FlightMission.class, FlightMission::getId, FlightPlan::getFlightMissionId)
                .leftJoin(FlightDemand.class, FlightDemand::getId, FlightMission::getFlightDemandId)
                .leftJoin(Cargo.class, Cargo::getDemandId, FlightDemand::getId)
                .leftJoin(AircraftModel.class, AircraftModel::getId, FlightPlan::getAircraftModelId)
                .leftJoin(ControlLinkType.class, ControlLinkType::getId, FlightPlan::getControlLinkTypeId)
                .selectAs(SysUser::getUserName, FlightPlan::getShipLoadPersonName)
                .leftJoin(SysUser.class, SysUser::getUserId, FlightPlan::getShipLoadPerson)
                .selectAs(UnloadPerson::getUserName, FlightPlan::getReceiveUnloadPersonName)
                .leftJoin(UnloadPerson.class, UnloadPerson::getUserId, FlightPlan::getReceiveUnloadPerson)
                .selectAs(Carrier::getName, FlightPlan::getCarrierName)
                .leftJoin(Carrier.class, Carrier::getId, FlightPlan::getCarrierId)
                .eq(FlightPlan::getId, id);

        FlightPlan flightPlan = flightPlanMapper.selectJoinOne(FlightPlan.class, mpjBaseJoin);
        return flightPlan;
    }

    @Override
    public int saveFlightPlan(FlightPlan flightPlan) {

        flightPlan.setStatus(PlanApprovalStatus.PENDING.getCode());

        String flightMissionId = flightPlan.getFlightMissionId();
        if (flightMissionId != null) {
            FlightMission flightMission = flightMissionMapper.selectById(flightMissionId);
            flightPlan.setTakeoffAirportId(flightMission.getTakeoffAirportId());
            flightPlan.setLandAirportId(flightMission.getLandAirportId());
            flightPlan.setEstimatedLoadWeight(flightMission.getEstimatedLoadWeight());
        }
        flightPlan.setPlanNo(codeGeneratorService.generatePlanNo());

        int rows = flightPlanMapper.insert(flightPlan);
        return rows;
    }

    @Override
    public int updateFlightPlan(FlightPlan flightPlan) {
//        UpdateWrapper<FlightPlan> updateWrapper = new UpdateWrapper<>();
        int rows = flightPlanMapper.updateById(flightPlan);
        return rows;
    }

    @Override
    public Map<String, Object> getSummaryByPlanId(String flightPlanId) {

        FlightPlan flightPlan = this.getInfoById(flightPlanId);
        FlightPlanExecution flightPlanExecution = flightPlanExecutionService.getInfoByPlanId(flightPlanId);
        FlightSummaryVo flightSummaryVoPlan = getFlightSummaryVoPlan(flightPlan);
        FlightSummaryVo flightSummaryVoReal = getFlightSummaryVoReal(flightPlanExecution, flightPlan);
        FlightSummaryVsVo flightSummaryVsVo = getFlightSummaryVsVo(flightPlanExecution, flightPlan);
        List<FlightRecord> flightRecords = flightRecordService.getInfoByPlanId(flightPlanId);

        HashMap<String, Object> map = new HashMap<>();
        map.put("plan", flightSummaryVoPlan);
        map.put("vs", flightSummaryVsVo);
        map.put("real", flightSummaryVoReal);
        map.put("flightRecords", flightRecords);

        return map;
    }

    @Override
    public List<FlightPlan> getFlightPlansByTimeRange(FlightPlanQuery query) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDateTime;

        switch (query.getTimeRange()) {
            case ONE_DAY:
                startDateTime = now.minusDays(30).withHour(0).withMinute(0).withSecond(0);
                break;
            case SEVEN_DAYS:
                startDateTime = now.minusDays(30).withHour(0).withMinute(0).withSecond(0);
                break;
            case THIRTY_DAYS:
                startDateTime = now.minusDays(30).withHour(0).withMinute(0).withSecond(0);
                break;
            default:
                throw new IllegalArgumentException("Invalid time range");
        }

        MPJLambdaWrapper<FlightPlan> mpjBaseJoin = new MPJLambdaWrapper<FlightPlan>()
                .selectAll(FlightPlan.class)
                .between(FlightPlan::getEstimatedStartTime, startDateTime, now);

        // 使用startDateTime和now作为查询条件
        List<FlightPlan> flightPlans = flightPlanMapper.selectList(mpjBaseJoin);
        // 使用startDateTime和now作为查询条件
        return flightPlans;
    }

    private static FlightSummaryVsVo getFlightSummaryVsVo(FlightPlanExecution flightPlanExecution, FlightPlan flightPlan) {
        FlightSummaryVsVo flightSummaryVsVo = new FlightSummaryVsVo();
        flightSummaryVsVo.setStartTimeDifference(
                DateUtils.calculateHoursDifference(flightPlanExecution.getActualStartTime(), flightPlan.getEstimatedStartTime())
        );
        flightSummaryVsVo.setEndTimeDifference(
                DateUtils.calculateHoursDifference(flightPlanExecution.getActualEndTime(), flightPlan.getEstimatedEndTime())
        );
        flightSummaryVsVo.setTotalMins(flightPlanExecution.getDurationFlown() - 0);
        flightSummaryVsVo.setShipLoadPersonName(
                flightPlanExecution.getShipLoadPerson().equals(flightPlan.getShipLoadPerson()) ? "正常" : "异常"
        );
        flightSummaryVsVo.setReceiveUnloadPersonName(
                flightPlanExecution.getReceiveUnloadPerson().equals(flightPlan.getReceiveUnloadPerson()) ? "正常" : "异常"
        );
        flightSummaryVsVo.setTotalTimes(flightPlanExecution.getTotalTimes() - 1);
        flightSummaryVsVo.setTotalLoadWeight(
                flightPlanExecution.getActualLoadWeight().subtract(flightPlan.getEstimatedLoadWeight())
        );
        flightSummaryVsVo.setCarrierName(
                flightPlanExecution.getCarrierId().equals(flightPlan.getCarrierId()) ? "正常" : "异常"
        );
        flightSummaryVsVo.setControlLinkTypeName(
                flightPlanExecution.getControlLinkTypeId().equals(flightPlan.getControlLinkTypeId()) ? "正常" : "异常"
        );
        return flightSummaryVsVo;
    }

    private static FlightSummaryVo getFlightSummaryVoReal(FlightPlanExecution flightPlanExecution, FlightPlan flightPlan) {
        FlightSummaryVo flightSummaryVoReal = new FlightSummaryVo();

        flightSummaryVoReal.setStartTime(flightPlanExecution.getActualStartTime());
        flightSummaryVoReal.setEndTime(flightPlanExecution.getActualEndTime());
        flightSummaryVoReal.setTotalMins(flightPlanExecution.getDurationFlown());
        flightSummaryVoReal.setShipLoadPersonName(flightPlanExecution.getShipLoadPersonName());
        flightSummaryVoReal.setReceiveUnloadPersonName(flightPlanExecution.getReceiveUnloadPersonName());
        flightSummaryVoReal.setTotalTimes(flightPlanExecution.getTotalTimes());
        flightSummaryVoReal.setTotalLoadWeight(flightPlanExecution.getActualLoadWeight());
        flightSummaryVoReal.setCarrierName(flightPlan.getCarrierName());
        flightSummaryVoReal.setControlLinkTypeName(flightPlan.getControlLinkTypeName());
        return flightSummaryVoReal;
    }

    private static FlightSummaryVo getFlightSummaryVoPlan(FlightPlan flightPlan) {
        FlightSummaryVo flightSummaryVoPlan = new FlightSummaryVo();
        flightSummaryVoPlan.setStartTime(flightPlan.getEstimatedStartTime());
        flightSummaryVoPlan.setEndTime(flightPlan.getEstimatedEndTime());
        flightSummaryVoPlan.setTotalMins(null);
        flightSummaryVoPlan.setShipLoadPersonName(flightPlan.getShipLoadPersonName());
        flightSummaryVoPlan.setReceiveUnloadPersonName(flightPlan.getReceiveUnloadPersonName());
        flightSummaryVoPlan.setTotalTimes(1);
        flightSummaryVoPlan.setTotalLoadWeight(flightPlan.getEstimatedLoadWeight());
        flightSummaryVoPlan.setCarrierName(flightPlan.getCarrierName());
        flightSummaryVoPlan.setControlLinkTypeName(flightPlan.getControlLinkTypeName());
        return flightSummaryVoPlan;
    }



}