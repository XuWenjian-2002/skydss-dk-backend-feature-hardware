package com.skydss.module.skydssactiviti.flightmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.datasource.annotation.Slave;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyAircraft;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyAirspace;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyOperator;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAircraftMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAirspaceMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.query.FlightPlanApplyQuery;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyMapper;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.system.api.RemoteFileService;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * 飞行计划申请表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-09-20
 */
@Service
@Slave
public class FlightPlanApplyServiceImpl extends ServiceImpl<FlightPlanApplyMapper, FlightPlanApply> implements IFlightPlanApplyService {

    @Autowired
    private FlightPlanApplyMapper flightPlanApplyMapper;

    @Autowired
    private FlightPlanApplyAircraftMapper flightPlanApplyAircraftMapper;

    @Autowired
    private FlightPlanApplyOperatorMapper flightPlanApplyOperatorMapper;

    @Autowired
    private FlightPlanApplyAirspaceMapper flightPlanApplyAirspaceMapper;


    @Override
    public IPage<FlightPlanApply> getFlightPlanApplysPage(FlightPlanApplyQuery query) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        Page<FlightPlanApply> page = new Page<>(query.getPage(), query.getSize());
        page=flightPlanApplyMapper.getFlightPlanApplysPage(page,query.getSearchValue(),sysUser.getUserId().toString());
        return page;
    }

    @Override
    public FlightPlanApply getInfoById(String id) {
        FlightPlanApply flightPlanApply = flightPlanApplyMapper.selectById(id);
        return flightPlanApply;
    }

    @Override
    public int saveFlightPlanApply(FlightPlanApply flightPlanApply) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        flightPlanApply.setApplicant(sysUser.getUserId().toString());
        flightPlanApply.setApprovalName("飞行活动申请");
        flightPlanApply.setPlanReqNo(UUID.randomUUID().toString());
        int rows = flightPlanApplyMapper.insert(flightPlanApply);
        return rows;
    }

    @Override
    public int saveFlightPlanApplyById(String id) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        FlightPlanApply flightPlanApply = flightPlanApplyMapper.selectById(id);
        flightPlanApply.setId(null);
        flightPlanApply.setTakeoffConfirmation(null);
        flightPlanApply.setLandingReport(null);
        flightPlanApply.setCreateBy(null);
        flightPlanApply.setUpdateBy(null);
        flightPlanApply.setCreateTime(null);
        flightPlanApply.setUpdateTime(null);
        flightPlanApply.setApplicant(sysUser.getUserId().toString());
        flightPlanApply.setPlanReqNo(UUID.randomUUID().toString());
        flightPlanApply.setState("编辑");
        int rows = flightPlanApplyMapper.insert(flightPlanApply);


        QueryWrapper<FlightPlanApplyAircraft> wrapper = new QueryWrapper<>();
        wrapper.eq("flight_plan_apply_id",id);
        List<FlightPlanApplyAircraft> flightPlanApplyAircrafts = flightPlanApplyAircraftMapper.selectList(wrapper);

        //关联航空器表
        for (FlightPlanApplyAircraft aircraftId : flightPlanApplyAircrafts){
            System.out.println("aircraftId:"+aircraftId);
            FlightPlanApplyAircraft flightPlanApplyAircraft = new FlightPlanApplyAircraft();
            flightPlanApplyAircraft.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAircraft.setAircraftId(aircraftId.getAircraftId());
            flightPlanApplyAircraftMapper.insert(flightPlanApplyAircraft);
        }

        QueryWrapper<FlightPlanApplyOperator> wrapperOperator = new QueryWrapper<>();
        wrapperOperator.eq("flight_plan_apply_id",id);
        List<FlightPlanApplyOperator> flightPlanApplyOperators = flightPlanApplyOperatorMapper.selectList(wrapperOperator);
        //关联操作员表
        for(FlightPlanApplyOperator operatorId : flightPlanApplyOperators){
            FlightPlanApplyOperator flightPlanApplyOperator = new FlightPlanApplyOperator();
            flightPlanApplyOperator.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyOperator.setAircraftOparatorId(operatorId.getAircraftOparatorId());
            flightPlanApplyOperatorMapper.insert(flightPlanApplyOperator);
        }

        QueryWrapper<FlightPlanApplyAirspace> wrapperAirspace = new QueryWrapper<>();
        wrapperAirspace.eq("flight_plan_apply_id",id);
        List<FlightPlanApplyAirspace> flightPlanApplyAirspaces = flightPlanApplyAirspaceMapper.selectList(wrapperAirspace);
        //关联机场表
        for (FlightPlanApplyAirspace airspace_ids :flightPlanApplyAirspaces){
            FlightPlanApplyAirspace flightPlanApplyAirspace = new FlightPlanApplyAirspace();
            flightPlanApplyAirspace.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAirspace.setAirspaceId(airspace_ids.getAirspaceId());
            flightPlanApplyAirspaceMapper.insert(flightPlanApplyAirspace);
        }

        return rows;
    }

    @Override
    public int updateFlightPlanApply(FlightPlanApply flightPlanApply) {
        UpdateWrapper<FlightPlanApply> updateWrapper = new UpdateWrapper<>();
        int rows = flightPlanApplyMapper.updateById(flightPlanApply);
        return rows;
    }

    @Override
    public String getFlightPlanApplyId(FlightPlanApply flightPlanApply) {
        LambdaQueryWrapper<FlightPlanApply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FlightPlanApply::getReqSerialNo, flightPlanApply.getReqSerialNo());
        String id = flightPlanApplyMapper.selectOne(queryWrapper).getId();
        return id;
    }

    @Override
    public HashMap<String, Object> getInfoListById(String id) {
        //航空器信息
        LambdaQueryWrapper<FlightPlanApplyAircraft> queryWrapper = new LambdaQueryWrapper<FlightPlanApplyAircraft>()
                .eq(FlightPlanApplyAircraft::getFlightPlanApplyId,id);
        List<FlightPlanApplyAircraft> ids = flightPlanApplyAircraftMapper.selectList(queryWrapper);
        int size = ids.size();
        String[] stringsAircraft = new String[size];
        for (int i = 0; i < size; i++) {
            stringsAircraft[i] = ids.get(i).getAircraftId();
        }

        //操控员信息
        LambdaQueryWrapper<FlightPlanApplyOperator> queryWrapperOperator = new LambdaQueryWrapper<FlightPlanApplyOperator>()
                .eq(FlightPlanApplyOperator::getFlightPlanApplyId,id);
        List<FlightPlanApplyOperator> idsOperator = flightPlanApplyOperatorMapper.selectList(queryWrapperOperator);
        int sizeOperator = idsOperator.size();
        String[] stringsOperator = new String[sizeOperator];
        for (int i = 0; i < sizeOperator; i++) {
            stringsOperator[i] = idsOperator.get(i).getAircraftOparatorId();
        }

        //空域
        LambdaQueryWrapper<FlightPlanApplyAirspace> queryWrapperAirspace = new LambdaQueryWrapper<FlightPlanApplyAirspace>()
                .eq(FlightPlanApplyAirspace::getFlightPlanApplyId,id);
        List<FlightPlanApplyAirspace> idsAirspace = flightPlanApplyAirspaceMapper.selectList(queryWrapperAirspace);
        int sizeAirspace = idsAirspace.size();
        String[] stringsAirspace = new String[sizeAirspace];
        for (int i = 0; i < sizeAirspace; i++) {
            stringsAirspace[i] = idsAirspace.get(i).getAirspaceId();
        }

        HashMap<String, Object> strings = new HashMap<>();
        strings.put("aircraft",stringsAircraft);
        strings.put("operator",stringsOperator);
        strings.put("airspace",stringsAirspace);

        return strings;
    }


    @Override
    public List<FlightPlanApply> getFlightPlanApplys(String day) {
        String days = day + " DAY";
        return flightPlanApplyMapper.getFlightPlanApplys(days);
    }
}