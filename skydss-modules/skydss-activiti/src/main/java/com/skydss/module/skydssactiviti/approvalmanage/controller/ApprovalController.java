package com.skydss.module.skydssactiviti.approvalmanage.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.query.FlightPlanApplyQuery;
import com.skydss.module.skydssactiviti.flightmanage.service.IAircraftOperatorService;
import com.skydss.module.skydssactiviti.approvalmanage.service.IApprovalService;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyApprovalService;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.system.api.RemoteDataCenterService;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 审批管理
 *
 * @author YLP
 * @date 2024-09-20
 */
@RestController
@RequestMapping("/approval")
public class ApprovalController extends BaseController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private IFlightPlanApplyApprovalService flightPlanApplyApprovalService;

    @Autowired
    private IApprovalService approvalService;

    @Autowired
    private IFlightPlanApplyService flightPlanApplyService;

    @Autowired
    private RemoteDataCenterService remoteDataCenterService;

    @Autowired
    private IAircraftOperatorService aircraftOperatorService;




    /**
     * 查询当前用户的待办任务
     */
    @PostMapping("/list")
    public AjaxResult getTasks(@RequestBody FlightPlanApplyQuery query) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        String assignee =sysUser.getUserId().toString();
        Page<Map<String, Object>> userTasksWithBusinessInfo = approvalService.getUserTasksWithBusinessInfo(assignee,query);
        return success(userTasksWithBusinessInfo);
    }


    /**
     * 查询当前用户的已完成任务
     */
    @PostMapping("/finishlist")
    public AjaxResult getFinishTasks(@RequestBody FlightPlanApplyQuery query) {
        System.out.println(query);
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        String assignee =sysUser.getUserId().toString();
        Page<Map<String, Object>> userTasksWithBusinessInfo = approvalService.getUserFinishTasksWithBusinessInfo(assignee,query);
        return success(userTasksWithBusinessInfo);
    }


    /**
     * 查询当前用户的已完成任务：任务节点信息
     */
    @PostMapping("/nodelist")
    public AjaxResult getFinishTasksNode(String taskId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        String assignee =sysUser.getUserId().toString();
        Map<String, Object> completedTaskDetailsWithBusinessInfo = approvalService.getCompletedTaskDetailsWithTaskId(taskId);
        return success(completedTaskDetailsWithBusinessInfo);
    }


}
