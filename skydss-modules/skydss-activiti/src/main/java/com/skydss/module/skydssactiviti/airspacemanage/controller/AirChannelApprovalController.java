package com.skydss.module.skydssactiviti.airspacemanage.controller;


import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.airspacemanage.service.IAirChannelApprovalService;
import com.skydss.module.skydssactiviti.airspacemanage.service.IAirLineApprovalService;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.RemoteManageService;
import com.skydss.system.api.domain.AirspaceRoute;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 航道申请 前端控制器
 *
 * @author YLP
 * @date 2024-09-20
 */
@RestController
@RequestMapping("/airchannel")
public class AirChannelApprovalController extends BaseController {
    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    private TaskService taskService;

    @Autowired
    private com.skydss.common.security.service.TokenService TokenService;


    @Autowired
    private IAirChannelApprovalService airChannelApprovalService;

    @Autowired
    private RemoteManageService remoteManageService;



    /**
     * 启动航道申请流程
     */
    @PostMapping("/start")
    public AjaxResult startAirspaceProcess(@RequestBody AirspaceRoute airspaceRoute) {
//        LoginUser loginUser = TokenService.getLoginUser(airspaceRoute)
//
//        System.out.println(loginUser.getSysUser().getUserName());

        return  success(airChannelApprovalService.start(airspaceRoute));
    }


    /**
     * 执行航道审批操作
     */
    @PostMapping("/complete")
    public AjaxResult completeTask(String taskId, String approvalOpinion,boolean approved,AirspaceRoute airspaceRoute) {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());

        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("approvalOpinion", approvalOpinion);
        variables.put("supervisor", sysUser.getUserId());
        taskService.complete(taskId, variables);
        remoteManageService.edit(airspaceRoute);
        return success("航道任务已完成，审批结果：" + (approved ? "通过" : "拒绝"));
    }







}
