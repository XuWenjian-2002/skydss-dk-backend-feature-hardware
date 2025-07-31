package com.skydss.module.skydssactiviti.airspacemanage.controller;


import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.airspacemanage.service.IAirLineApprovalService;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.RemoteManageService;
import com.skydss.system.api.domain.AirspaceLine;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 航线申请 前端控制器
 *
 * @author YLP
 * @date 2024-09-20
 */
@RestController
@RequestMapping("/airline")
public class AirLineApprovalController extends BaseController {
    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    private TaskService taskService;


    @Autowired
    private IAirLineApprovalService airLineApprovalService;
    @Autowired
    private RemoteManageService remoteManageService;




    /**
     * 启动航线申请流程
     */

    @PostMapping("/start")
    public AjaxResult startAirspaceProcess(@RequestBody AirspaceLine airspaceLine) {
        System.out.println("1111111111111");

        return  success(airLineApprovalService.start(airspaceLine));
    }


    /**
     * 执行航线审批操作
     */
    @PostMapping("/complete")
    public AjaxResult completeTask(String taskId, String approvalOpinion,boolean approved,AirspaceLine airspaceLine) {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());

        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("approvalOpinion", approvalOpinion);
        variables.put("supervisor", sysUser.getUserId());
        taskService.complete(taskId, variables);
        remoteManageService.edit(airspaceLine);
        return success("航线任务已完成，审批结果：" + (approved ? "通过" : "拒绝"));
    }






}
