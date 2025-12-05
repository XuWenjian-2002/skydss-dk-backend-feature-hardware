package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.entity.FlightPlan;
import com.skydss.manage.query.FlightPlanQuery;
import com.skydss.manage.service.IFlightPlanService;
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
import java.util.Map;

/**
* 飞行计划 前端控制器
*
* @author yjh
* @date 2024-08-26
*/
@RestController
@RequestMapping("/flightPlan")
public class FlightPlanController extends BaseController{

    @Autowired
    private IFlightPlanService flightPlanService;

    /**
    * 查询飞行计划列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightPlanQuery flightPlanQuery){
        return success(flightPlanService.getFlightPlansPage(flightPlanQuery));
    }

    /**
    * 获取飞行计划详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightPlanService.getInfoById(id));
    }

    /**
    * 新增飞行计划
    */
    @Log(title = "飞行计划管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlightPlan flightPlan){
        return toAjax(flightPlanService.saveFlightPlan(flightPlan));
    }

    /**
    * 修改飞行计划
    */
    @Log(title = "飞行计划管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlightPlan flightPlan){
        return toAjax(flightPlanService.updateFlightPlan(flightPlan));
    }

    /**
    * 删除飞行计划
    */
    @Log(title = "飞行计划管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightPlanService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 审批飞行计划
     *
     * @return AjaxResult
     */
    @Log(title = "飞行计划审批", businessType = BusinessType.UPDATE)
    @PostMapping("/approve")
    public AjaxResult approvePlan(@RequestBody Map<String, String> requestBody) {

        FlightPlan flightPlan = new FlightPlan();
        flightPlan.setId(requestBody.get("id"));
        flightPlan.setStatus(requestBody.get("status"));
        flightPlan.setApprovalOpinion(requestBody.get("approvalOpinion"));
        int isApproved = flightPlanService.updateFlightPlan(flightPlan);
        return toAjax(isApproved);
    }

    /**
     * 根据飞行计划id获取飞行汇总
     */
    @GetMapping("/summary/{flightPlanId}")
    public AjaxResult geSummaryByPlanId(@PathVariable("flightPlanId") String flightPlanId){
        return success(flightPlanService.getSummaryByPlanId(flightPlanId));
    }

    /**
     * 根据时间范围查询飞行计划
     */
    @PostMapping("/plansByTimeRange")
    public AjaxResult getFlightPlansByTimeRange(@RequestBody FlightPlanQuery flightPlanQuery) {
        return success(flightPlanService.getFlightPlansByTimeRange(flightPlanQuery));
    }
}
