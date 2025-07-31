package com.skydss.module.skydssactiviti.flightmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;

import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyAircraft;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAircraftMapper;
import com.skydss.system.api.RemoteDataCenterService;
import com.skydss.system.api.domain.Aircraft;
import com.skydss.system.api.domain.AircraftQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;


/**
* 航空器 前端控制器
*
* @author yjh、ylp
* @date 2024-08-12
*/
@RestController
@RequestMapping("/aircraft")
public class AircraftController extends BaseController{



    @Autowired
    private RemoteDataCenterService remoteDataCenterService;

    @Autowired
    private FlightPlanApplyAircraftMapper flightPlanApplyAircraftMapper;


    /**
     * 飞行活动申请：获取航空器列表信息
     */
    @PostMapping("list")
    public AjaxResult getInfoPage(@RequestBody AircraftQuery query){

        return  remoteDataCenterService.getInfoPage(query);
    }


    /**
     * 飞行活动申请：根据一串ID筛选航空器
     */

    @GetMapping("{ids}")
    public AjaxResult getByIds(@PathVariable("ids") String[] ids){
        return remoteDataCenterService.getByIds(ids);
    }

    /**
     * 飞行活动详情页（航空器信息）：根据飞行活动申请ID获取航空器列表
     */
    @GetMapping("getListByIds/{id}")
    public AjaxResult getListByIds(@PathVariable("id") String id){
        LambdaQueryWrapper<FlightPlanApplyAircraft> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FlightPlanApplyAircraft::getFlightPlanApplyId,id);
        List<FlightPlanApplyAircraft> ids = flightPlanApplyAircraftMapper.selectList(queryWrapper);
        int size = ids.size();
        String[] strings = new String[size];
        for (int i = 0; i < size; i++) {
            strings[i] = ids.get(i).getAircraftId();
        }
        return remoteDataCenterService.getByIds(strings);
    }



}
