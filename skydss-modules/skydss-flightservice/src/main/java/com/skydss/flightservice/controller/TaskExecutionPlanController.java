package com.skydss.flightservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.flightservice.domain.dto.TaskExecutionPlanData;
import com.skydss.flightservice.domain.enums.TimeRangeEnum;
import com.skydss.flightservice.domain.form.ExecutingTaskQueryForm;
import com.skydss.flightservice.domain.form.InspectionTasksQueryForm;
import com.skydss.flightservice.domain.form.TaskExecutionPlanQueryForm;
import com.skydss.flightservice.domain.form.TaskExecutionPlanStatusForm;
import com.skydss.flightservice.domain.vo.ExecutingTaskDetailVO;
import com.skydss.flightservice.domain.vo.TaskExecutionDetailVO;
import com.skydss.flightservice.domain.vo.TaskExecutionPlanVO;
import com.skydss.flightservice.service.ITaskExecutionPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.skydss.common.core.web.controller.BaseController;

import java.time.LocalDate;
import java.util.List;

/**
* 任务执行计划，发布时写入，记录任务的执行计划信息 前端控制器
*
* @author yjh
* @date 2025-07-04
*/
@Slf4j
@RestController
@Tag(name = "任务执行计划管理模块", description = "提供任务执行计划管理接口")
public class TaskExecutionPlanController extends BaseController{

    @Autowired
    private ITaskExecutionPlanService taskExecutionPlanService;

    @Operation(summary = "查询当天需要执行的任务执行计划")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @GetMapping("/taskExecutionPlan/queryTaskExecutionPlansToday")
    public AjaxResult queryTaskExecutionPlansToday() {
        List<TaskExecutionPlanData> taskExecutionPlansToday = taskExecutionPlanService.selectTaskExecutionPlanData(LocalDate.now(), null);
        return AjaxResult.success(taskExecutionPlansToday);
    }

    @Operation(summary = "修改任务执行计划状态")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.UPDATE)
    @PutMapping("/taskExecutionPlan/updateStatus")
    public AjaxResult updateTaskExecutionPlanStatus(@RequestBody @Valid TaskExecutionPlanStatusForm form) {
        log.info("修改任务执行计划状态：{}", form);
        String result = taskExecutionPlanService.updateTaskExecutionPlanStatus(form);
        return result == null ? AjaxResult.success() : AjaxResult.error(result);
    }

    @Operation(summary = "查询任务执行计划列表")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/taskExecutionPlan/queryTaskExecutionPlans")
    public AjaxResult queryTaskExecutionPlans(@RequestBody @Valid TaskExecutionPlanQueryForm form) {
        IPage<TaskExecutionPlanVO> taskExecutionPlansPage = taskExecutionPlanService.selectTaskExecutionPlansPage(form);
        return AjaxResult.success(taskExecutionPlansPage);
    }

    @Operation(summary = "根据时间范围查询任务执行计划列表")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @GetMapping("/taskExecutionPlan/queryByTimeRange")
    public AjaxResult queryByTimeRange(@RequestParam TimeRangeEnum rangeType) {
        List<TaskExecutionPlanVO> taskExecutionPlans = taskExecutionPlanService.selectTaskExecutionPlansByTimeRange(rangeType);
        return AjaxResult.success(taskExecutionPlans);
    }

    @Operation(summary = "查询巡检任务列表")
    @Log(title = "巡检管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/inspection/tasks")
    public AjaxResult queryInspectionTasks(@RequestBody @Valid InspectionTasksQueryForm form) {
        IPage<TaskExecutionPlanVO> inspectionTasksPage = taskExecutionPlanService.selectInspectionTasksPage(form);
        return AjaxResult.success(inspectionTasksPage);
    }

    @Operation(summary = "查询巡检历史任务详情接口")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @GetMapping("/inspection/task/{id}")
    public AjaxResult getInspectionTaskDetails(@PathVariable("id") Integer taskId) {
        TaskExecutionDetailVO taskDetail = taskExecutionPlanService.getTaskExecutionDetails(taskId);
        return taskDetail != null ? AjaxResult.success(taskDetail) : AjaxResult.warn("未找到对应的任务信息");
    }

    @Operation(summary = "查询无人机正在执行的任务")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @GetMapping("/taskExecutionPlan/queryTaskExecutionPlanByDroneSn")
    public AjaxResult queryTaskExecutionPlanByDeviceSn(@RequestParam @NotBlank(message = "设备SN码不能为空") String sn) {
        TaskExecutionPlanVO taskExecutionPlanVO = taskExecutionPlanService.selectTaskExecutionPlanByDeviceSn(sn);
        return taskExecutionPlanVO == null ? AjaxResult.warn("未找到对应的任务信息") : AjaxResult.success(taskExecutionPlanVO);
    }

    @Operation(summary = "通过SN码查询执行中任务详情（status为2，包含dss_flight_service_task任务信息、关联的图片和视频信息）")
    @Log(title = "任务执行计划管理", businessType = com.skydss.common.log.enums.BusinessType.OTHER)
    @PostMapping("/inspection/executingTask")
    public AjaxResult queryExecutingTaskDetail(@RequestBody @Valid ExecutingTaskQueryForm form) {
        ExecutingTaskDetailVO detailVO = taskExecutionPlanService.selectExecutingTaskDetailByDroneSn(form.getDroneSn());
        return detailVO == null ? AjaxResult.warn("未找到对应的任务信息") : AjaxResult.success(detailVO);
    }

}
