package com.skydss.module.skydssactiviti.flightmanage.service;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.mapper.SysUserMapper;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 飞行服务审批服务类
 *
 * @author plc
 * @date 2025-06-30
 */
@Service
@Transactional
public class IFlightServiceApprovalService {

    @Autowired
    private TaskService taskService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 启动飞行服务审批流程
     *
     * @param flightServiceInfo 飞行服务信息
     * @return 审批流程启动结果
     */
    public Map<String, Object>startFlightServiceApproval(Map<String, Object> flightServiceInfo) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());

        String applicant = sysUser.getUserId().toString();
        
        String supervisor = "1"; // 默认审批人ID

        // 从传入的信息中获取业务ID
        String businessKey = flightServiceInfo.get("id").toString();
        String serviceName = flightServiceInfo.get("name") != null ? flightServiceInfo.get("name").toString() : "飞行服务";

        Map<String, Object> variables = new HashMap<>();
        variables.put("applicant", applicant);
        variables.put("supervisor", supervisor);
        System.out.println("businessKey:" + businessKey);
        System.out.println("variables:" + variables);
        // 启动审批流程
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("flightservice", businessKey, variables);
        System.out.println("processInstance:" + processInstance);
        // 设置审批流程变量
        if (processInstance != null) {
            runtimeService.setVariable(processInstance.getId(), "approvalName", "飞行服务审批");
            runtimeService.setVariable(processInstance.getId(), "name", serviceName);
            runtimeService.setVariable(processInstance.getId(), "color", "blue");
        }

        System.out.println("飞行服务审批流程启动，processInstanceId: " + processInstance.getId());
//        return "飞行服务审批流程已启动，已创建审批" + processInstance.getId();
        Map<String, Object> result = new HashMap<>();
        result.put("msg", "飞行服务审批流程已启动");
        result.put("processInstanceId", processInstance.getId());
        return result;
    }
    /**
     * 根据businessKey获取飞行服务审批流程的各个节点处理信息
     *
     * @param businessKey 业务ID
     * @return 包含任务信息、流程节点处理信息的List
     */
    public List<Map<String, Object>> getTaskDetailsWithBusinessKey(String businessKey) {
        List<Map<String, Object>> tasksWithBusinessInfo = new ArrayList<>();
        
        // 1. 查询待办任务
        List<Task> pendingTasks = taskService.createTaskQuery()
                .processInstanceBusinessKey(businessKey)
                .list();

        if (pendingTasks != null) {
            // 2. 遍历每个任务，获取其对应的业务信息
            for (Task task : pendingTasks) {
                String processInstanceId = task.getProcessInstanceId();
                
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("taskName", task.getName());
                String userName = sysUserMapper.selectSysUserById(Long.valueOf(task.getAssignee())).getUserName();
                taskInfo.put("assignee", userName);
                taskInfo.put("processInstanceId", processInstanceId);
                taskInfo.put("approvalOpinion", "无");
                taskInfo.put("createTime", task.getCreateTime());
                tasksWithBusinessInfo.add(taskInfo);
            }
        }

        // 3. 查询已办任务
        List<HistoricTaskInstance> completedTasks = historyService.createHistoricTaskInstanceQuery()
                .processInstanceBusinessKey(businessKey)
                .finished()
                .list();

        if (completedTasks != null) {
            for (HistoricTaskInstance task : completedTasks) {
                String processInstanceId = task.getProcessInstanceId();

                HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();

                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("taskId", task.getId());
                taskInfo.put("taskName", task.getName());
                String userName = sysUserMapper.selectSysUserById(Long.valueOf(task.getAssignee())).getUserName();
                taskInfo.put("assignee", userName);
                taskInfo.put("createTime", task.getCreateTime());

                String approved = null;
                if (historicProcessInstance != null) {
                    // 查询该历史流程实例下的所有历史变量实例
                    List<HistoricVariableInstance> variableInstances = historyService.createHistoricVariableInstanceQuery()
                            .processInstanceId(historicProcessInstance.getId())
                            .list();

                    for (HistoricVariableInstance variableInstance : variableInstances) {
                        if ("approvalOpinion".equals(variableInstance.getVariableName())) {
                            taskInfo.put("approvalOpinion", variableInstance.getValue());
                        }

                        if ("approved".equals(variableInstance.getVariableName())) {
                            approved = variableInstance.getValue().toString();
                            taskInfo.put("approved", approved);
                        }
                    }
                }
                tasksWithBusinessInfo.add(taskInfo);
            }
        }

        return tasksWithBusinessInfo;
    }

    /**
     * 撤回飞行服务审批流程
     * @param processInstanceId 流程实例ID
     * @param reason 驳回原因
     * @return 标准响应结构
     */
    public Map<String, Object> revokeFlightService(String processInstanceId, String reason) {
        runtimeService.deleteProcessInstance(processInstanceId, reason != null ? reason : "用户撤回");
        Map<String, Object> data = new HashMap<>();
        data.put("msg", "飞行服务审批流程已撤回");
        data.put("processInstanceId", processInstanceId);
        data.put("reason", reason);
        Map<String, Object> result = new HashMap<>();
        result.put("msg", "操作成功");
        result.put("code", 200);
        result.put("data", data);
        return result;
    }

} 