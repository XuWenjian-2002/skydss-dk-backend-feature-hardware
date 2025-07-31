package com.skydss.module.skydssactiviti.flightmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.module.skydssactiviti.flightmanage.entity.AircraftOperator;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyAircraft;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyOperator;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.query.AircraftOperatorQuery;
import com.skydss.module.skydssactiviti.flightmanage.service.IAircraftOperatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
* 无人机操控员登记信息 前端控制器
*
* @author YLP
* @date 2024-10-14
*/
@RestController
@RequestMapping("/aircraftOperator")
public class AircraftOperatorController extends BaseController{

    @Autowired
    private IAircraftOperatorService aircraftOperatorService;

    @Autowired
    private FlightPlanApplyOperatorMapper flightPlanApplyOperatorMapper;

    /**
     * 飞行活动申请：查询aircraft_operator列表
     */
    @PostMapping("/listby")
    public AjaxResult listByAircraftOperatorQuery(@RequestBody AircraftOperatorQuery aircraftOperatorQuery){
        return success(aircraftOperatorService.getAircraftOperatorsPageByAircraftOperatorQuery(aircraftOperatorQuery));
    }

    /**
     * 飞行活动申请：选择操控员后根据一串ID筛选操控员，获取列表信息
     */

    @GetMapping("/ids/{ids}")
    public AjaxResult getByIds(@PathVariable("ids") String[] ids){
        List<AircraftOperator> aircrafts = aircraftOperatorService.getBaseMapper().selectBatchIds(Arrays.asList(ids));
        return success(aircrafts);
    }

    /**
     * 飞行活动详情页（操控员信息）：根据飞行活动申请ID获取操控员列表
     */

    @GetMapping("/getById/{id}")
    public AjaxResult getById(@PathVariable("id") String id){
        LambdaQueryWrapper<FlightPlanApplyOperator> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FlightPlanApplyOperator::getFlightPlanApplyId,id);
        List<FlightPlanApplyOperator> ids = flightPlanApplyOperatorMapper.selectList(queryWrapper);
        System.out.println(ids.get(0));
        int size = ids.size();
        String[] strings = new String[size];
        for (int i = 0; i < size; i++) {
            strings[i] = ids.get(i).getAircraftOparatorId();
        }
        List<AircraftOperator> aircrafts = aircraftOperatorService.getBaseMapper().selectBatchIds(Arrays.asList(strings));
        return success(aircrafts);
    }

    /**
    *  操控员管理 查询aircraft_operator列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody AircraftOperatorQuery aircraftOperatorQuery){
        return success(aircraftOperatorService.getAircraftOperatorsPage(aircraftOperatorQuery));
    }



    /**
    * 操控员管理 获取aircraft_operator详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(aircraftOperatorService.getInfoById(id));
    }

    /**
    * 操控员管理 新增aircraft_operator
    */
    @Log(title = "aircraft_operator管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AircraftOperator aircraftOperator){
        return toAjax(aircraftOperatorService.saveAircraftOperator(aircraftOperator));
    }

    /**
    * 操控员管理 修改aircraft_operator
    */
    @Log(title = "aircraft_operator管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AircraftOperator aircraftOperator){
        return toAjax(aircraftOperatorService.updateAircraftOperator(aircraftOperator));
    }

    /**
    * 操控员管理 删除aircraft_operator
    */
    @Log(title = "aircraft_operator管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(aircraftOperatorService.removeBatchByIds(Arrays.asList(ids)));
    }
}
