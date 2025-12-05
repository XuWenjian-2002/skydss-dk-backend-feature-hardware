package com.skydss.module.skydssactiviti.flightmanage.controller;

import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightServiceApprovalService;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.FlightServiceFeignClient;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.form.FlightServiceApproveStatusForm;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 飞行服务审批 前端控制器
 *
 * @author PLC
 */

@RestController
@RequestMapping("/flightservice")
public class FlightServiceApprovalController extends BaseController {
    
    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    private TaskService taskService;

    @Autowired
    private IFlightServiceApprovalService flightServiceApprovalService;

    @Autowired
    private FlightServiceFeignClient flightServiceFeignClient;

    /**
     * 启动飞行服务审批流程
     */
    @Log(title = "飞行服务审批申请", businessType = BusinessType.INSERT)
    @PostMapping("/start")
    public AjaxResult startFlightServiceApproval(@RequestBody Map<String, Object> flightServiceInfo) {

        System.out.println("123" + flightServiceInfo);
        return success(flightServiceApprovalService.startFlightServiceApproval(flightServiceInfo));
    }

    /**
     * 执行飞行服务审批操作
     */
    @PostMapping("/complete")
    public Map<String, Object> completeTask(String taskId, String approvalOpinion, boolean approved,String id ) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());
        System.out.println("taskId" + taskId);
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("approvalOpinion", approvalOpinion);
        variables.put("businessKey", id);
        taskService.complete(taskId, variables);

        // 业务数据
        Map<String, Object> data = new HashMap<>();
        data.put("msg", "飞行服务审批任务已完成");
        data.put("taskId", taskId);
        data.put("approved", approved);
        data.put("approvalOpinion", approvalOpinion);
        data.put("businessKey", id);
        // 外层结构
        Map<String, Object> result = new HashMap<>();
        result.put("msg", "操作成功");
        result.put("code", 200);
        result.put("data", data);

        FlightServiceApproveStatusForm form = new FlightServiceApproveStatusForm();
        form.setId(Integer.valueOf(id));
        if (approved) {
            form.setApproveStatus(3);
        } else {
            form.setApproveStatus(4);
        }
        flightServiceFeignClient.updateFlightServiceApproveStatus(form);
        return result;
    }

    /**
     * 根据businessKey获取飞行服务审批流程的各个节点处理信息
     */
    @PostMapping("/getTaskDetailsWithBusinessKey")
    public AjaxResult getTaskDetailsWithBusinessKey(String businessKey) {
        return success(flightServiceApprovalService.getTaskDetailsWithBusinessKey(businessKey));
    }
    /**
     * 根据processInstanceId撤销飞行服务审批流程
     */

    @PostMapping("/revoke")
    public Map<String, Object> revokeFlightService(@RequestBody Map<String, String> body) {
        String processInstanceId = body.get("taskId");
        System.out.println("processInstanceId+" + processInstanceId);
        String reason = body.get("reason");
        return flightServiceApprovalService.revokeFlightService(processInstanceId, reason);
    }

} 