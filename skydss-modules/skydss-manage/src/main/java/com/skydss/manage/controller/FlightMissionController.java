package com.skydss.manage.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.manage.query.FlightMissionQuery;
import com.skydss.manage.service.IFlightMissionService;
import com.skydss.manage.validation.InsertGroup;
import com.skydss.manage.validation.UpdateGroup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.manage.entity.FlightMission;
import com.skydss.common.core.web.controller.BaseController;

import java.util.Arrays;
import java.util.Map;

/**
* 飞行任务 前端控制器
*
* @author yjh
* @date 2024-08-19
*/
@RestController
@RequestMapping("/flight/mission")
public class FlightMissionController extends BaseController{

    @Autowired
    private IFlightMissionService flightMissionService;

    /**
    * 查询flight_mission列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody FlightMissionQuery flightMissionQuery){
        return success(flightMissionService.getFlightMissionsPage(flightMissionQuery));
    }

    /**
    * 获取flight_mission详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(flightMissionService.getInfoById(id));
    }

    /**
    * 新增flight_mission
    */
    @Log(title = "flight_mission管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated(InsertGroup.class) @RequestBody FlightMission flightMission){
        return toAjax(flightMissionService.saveFlightMission(flightMission));
    }

    /**
    * 修改flight_mission
    */
    @Log(title = "flight_mission管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated(UpdateGroup.class) @RequestBody FlightMission flightMission){
        return toAjax(flightMissionService.updateFlightMission(flightMission));
    }

    /**
    * 删除flight_mission
    */
    @Log(title = "flight_mission管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(flightMissionService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
    * 修改审核状态和审核意见
    */
    /*@Log(title = "flight_mission管理", businessType = BusinessType.UPDATE)
    @PutMapping("/updateAuditStatus")
    public AjaxResult updateAuditStatus(@RequestBody FlightMission flightMission){
        return toAjax(flightMissionService.updateFlightMission(flightMission));
    }*/

    /**
     * 审批飞行任务
     *
     * @return AjaxResult
     */
    @Log(title = "飞行任务审批", businessType = BusinessType.UPDATE)
    @PostMapping("/approve")
    public AjaxResult approveMission(@RequestBody Map<String, String> requestBody) {

        FlightMission flightMission = new FlightMission();
        flightMission.setId(requestBody.get("id"));
        flightMission.setStatus(requestBody.get("status"));
        flightMission.setApprovalOpinion(requestBody.get("approvalOpinion"));
        int isApproved = flightMissionService.updateFlightMission(flightMission);
        return toAjax(isApproved);
    }

    /**
     * 查询尚未创建计划的任务列表
     */
    @GetMapping("/unplanned")
    public AjaxResult getUnplannedMissions() {
        return success(flightMissionService.getUnplannedMissions());
    }
}
