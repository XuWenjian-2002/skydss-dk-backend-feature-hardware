package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.FlightPlanExecution;
import com.skydss.manage.query.FlightPlanExecutionQuery;
import com.skydss.manage.service.IFlightPlanExecutionService;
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

import java.util.Arrays;

/**
* 飞行计划执行表 前端控制器
*
* @author yjh
* @date 2024-09-02
*/
@RestController
@RequestMapping("/flightPlanExecution")
public class FlightPlanExecutionController extends BaseController{

    @Autowired
    private IFlightPlanExecutionService flightPlanExecutionService;

    /**
    * 查询飞行计划执行表列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightPlanExecutionQuery flightPlanExecutionQuery){
        return success(flightPlanExecutionService.getFlightPlanExecutionsPage(flightPlanExecutionQuery));
    }

    /**
    * 获取飞行计划执行表详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightPlanExecutionService.getInfoById(id));
    }

    /**
    * 新增飞行计划执行表
    */
    @Log(title = "飞行计划执行表管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightPlanExecution flightPlanExecution){
        return toAjax(flightPlanExecutionService.saveFlightPlanExecution(flightPlanExecution));
    }

    /**
    * 修改飞行计划执行表
    */
    @Log(title = "飞行计划执行表管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightPlanExecution flightPlanExecution){
        return toAjax(flightPlanExecutionService.updateFlightPlanExecution(flightPlanExecution));
    }

    /**
    * 删除飞行计划执行表
    */
    @Log(title = "飞行计划执行表管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightPlanExecutionService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 根据飞行计划id获取飞行计划执行详细信息
     */
    @GetMapping("/byPlanId/{flightPlanId}")
    public AjaxResult getInfoByPlanId(@PathVariable("flightPlanId") String flightPlanId){
        return success(flightPlanExecutionService.getInfoByPlanId(flightPlanId));
    }
}
