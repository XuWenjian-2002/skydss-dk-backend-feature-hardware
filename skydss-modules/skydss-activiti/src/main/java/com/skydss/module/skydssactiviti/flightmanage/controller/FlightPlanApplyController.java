package com.skydss.module.skydssactiviti.flightmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.module.skydssactiviti.flightmanage.entity.*;
import com.skydss.module.skydssactiviti.flightmanage.mapper.AircraftOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAircraftMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAirspaceMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.query.AircraftOperatorQuery;
import com.skydss.module.skydssactiviti.flightmanage.query.FlightPlanApplyQuery;
import com.skydss.module.skydssactiviti.flightmanage.service.IAircraftOperatorService;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.system.api.RemoteDataCenterService;
import com.skydss.system.api.RemoteFileService;
import com.skydss.system.api.RemoteManageService;
import com.skydss.system.api.domain.Aircraft;
import com.skydss.system.api.domain.AircraftQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.core.web.controller.BaseController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
* 飞行计划申请表 前端控制器
*
* @author YLP
* @date 2024-09-20
*/
@RestController
@RequestMapping("/flightPlanApply")
public class FlightPlanApplyController extends BaseController{

    @Autowired
    private IFlightPlanApplyService flightPlanApplyService;

    @Autowired
    private RemoteDataCenterService remoteDataCenterService;

    @Autowired
    private RemoteManageService remoteManageService;

    @Autowired
    private FlightPlanApplyAircraftMapper flightPlanApplyAircraftMapper;

    @Autowired
    private FlightPlanApplyOperatorMapper flightPlanApplyOperatorMapper;

    @Autowired
    private FlightPlanApplyAirspaceMapper flightPlanApplyAirspaceMapper;
    @Autowired
    private AircraftOperatorMapper aircraftOperatorMapper;


    /**
    * 飞行活动详情页（申请信息）：获取flight_plan_apply详细信息
    */
    @GetMapping("/getFlightPlanApplyById/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
            FlightPlanApply infoById = flightPlanApplyService.getInfoById(id);
            String[] result = infoById.getInvolveTheFollowingActivities().split(",");
            infoById.setInvolveActivities(result);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < result.length; i++) {
                sb.append(result[i]);
                if (i < result.length - 1) {
                    sb.append(",");
                }
            }
            String result1 = sb.toString();
            infoById.setInvolveTheFollowingActivities(result1);
            return success(infoById);
    }

    /**
     * 飞行活动详情页（航空器信息）：根据飞行活动申请ID获取航空器列表
     */
    @PostMapping("/getAircraftPageById/{id}")
    public AjaxResult getAircraftPageById(@PathVariable("id") String id,@RequestBody AircraftQuery query){
        LambdaQueryWrapper<FlightPlanApplyAircraft> queryWrapper = new LambdaQueryWrapper<FlightPlanApplyAircraft>()
                .eq(FlightPlanApplyAircraft::getFlightPlanApplyId,id);
        List<FlightPlanApplyAircraft> ids = flightPlanApplyAircraftMapper.selectList(queryWrapper);
        int size = ids.size();
        String[] strings = new String[size];
        for (int i = 0; i < size; i++) {
            strings[i] = ids.get(i).getAircraftId();
        }
        return remoteDataCenterService.getByIdsPage(strings,query);
    }

    /**
     * 飞行活动详情页（操控员信息）：根据飞行活动申请ID获取操控员列表
     */

    @PostMapping("/getOperatorPageById/{id}")
    public AjaxResult getOperatorPageById(@PathVariable("id") String id,@RequestBody AircraftOperatorQuery query){
        System.out.println(query);
        LambdaQueryWrapper<FlightPlanApplyOperator> queryWrapper = new LambdaQueryWrapper<FlightPlanApplyOperator>()
                                .eq(FlightPlanApplyOperator::getFlightPlanApplyId,id);
        List<FlightPlanApplyOperator> ids = flightPlanApplyOperatorMapper.selectList(queryWrapper);
        int size = ids.size();
        String[] strings = new String[size];
        for (int i = 0; i < size; i++) {
            strings[i] = ids.get(i).getAircraftOparatorId();
        }

        IPage<AircraftOperator> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<AircraftOperator> mpjBaseJoin = new MPJLambdaWrapper<AircraftOperator>()
                .selectAll(AircraftOperator.class)
                           .in(AircraftOperator::getId, Arrays.asList(strings));
        IPage<AircraftOperator> aircraftIPage = aircraftOperatorMapper.selectJoinPage(page, AircraftOperator.class, mpjBaseJoin);
        return success(aircraftIPage);
    }


    /**
     * 飞行活动详情页（空域信息）：根据飞行活动申请ID获取空域列表
     */
    @GetMapping("/getAirspaceListById/{id}")
    public AjaxResult getAirspaceListById(@PathVariable("id") String id){
        LambdaQueryWrapper<FlightPlanApplyAirspace> queryWrapper = new LambdaQueryWrapper<FlightPlanApplyAirspace>()
                .eq(FlightPlanApplyAirspace::getFlightPlanApplyId,id);
        List<FlightPlanApplyAirspace> ids = flightPlanApplyAirspaceMapper.selectList(queryWrapper);
        int size = ids.size();
        String[] strings = new String[size];
        for (int i = 0; i < size; i++) {
            strings[i] = ids.get(i).getAirspaceId();
        }
        return remoteManageService.getInfo(strings);
    }



    /**
     * 修改：根据飞行活动申请ID获取列表数组
     */

    @GetMapping("/getInfoListById/{id}")
    public AjaxResult getInfoListtById(@PathVariable("id") String id){

        return success(flightPlanApplyService.getInfoListById(id));
    }


    /**
     * 查询flight_plan_apply列表
     */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightPlanApplyQuery flightPlanApplyQuery){
        return success(flightPlanApplyService.getFlightPlanApplysPage(flightPlanApplyQuery));
    }


    /**
     * 获取flight_plan_apply详细信息
     */
    @GetMapping("/id/{id}")
    public AjaxResult getInfoById(@PathVariable("id") String id){
        return success(flightPlanApplyService.getInfoById(id));
    }


    /**
    * 新增flight_plan_apply
    */
    @Log(title = "flight_plan_apply管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightPlanApply flightPlanApply){
        return toAjax(flightPlanApplyService.saveFlightPlanApply(flightPlanApply));
    }

    /**
     *  通过ID新增flight_plan_apply
     */
    @Log(title = "flight_plan_apply管理", businessType = BusinessType.INSERT)
    @GetMapping("/addById/{id}")
    public AjaxResult addById(@PathVariable("id") String id){
        return toAjax(flightPlanApplyService.saveFlightPlanApplyById(id));
    }

    /**
    * 修改flight_plan_apply
    */
    @Log(title = "flight_plan_apply管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightPlanApply flightPlanApply){
        return toAjax(flightPlanApplyService.updateFlightPlanApply(flightPlanApply));
    }

    /**
    * 删除flight_plan_apply
    */
    @Log(title = "flight_plan_apply管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightPlanApplyService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 查询flight_plan_apply列表,近1、7、30天
     */
    @PostMapping("/getListByDay")
    public AjaxResult getListByDay(String day){
        return success(flightPlanApplyService.getFlightPlanApplys(day));
    }

}
