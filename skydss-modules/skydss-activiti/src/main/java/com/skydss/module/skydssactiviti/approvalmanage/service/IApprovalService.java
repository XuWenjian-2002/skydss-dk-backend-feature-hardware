package com.skydss.module.skydssactiviti.approvalmanage.service;

import com.alibaba.fastjson2.util.DateUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import com.skydss.module.skydssactiviti.flightmanage.mapper.*;
import com.skydss.module.skydssactiviti.flightmanage.query.FlightPlanApplyQuery;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.domain.SysUser;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.*;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Objects;

@Service
@Transactional
public class IApprovalService {

    @Autowired
    private TaskService taskService;


    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private FlightPlanApplyMapper flightPlanApplyMapper;



    @Autowired
    private HistoryService historyService;


    @Autowired
    private SecurityUtil securityUtil;
    @Autowired
    private SysUserMapper sysUserMapper;


    //查询待办任务
    public Page<Map<String, Object>> getUserTasksWithBusinessInfo(String assignee, FlightPlanApplyQuery query) {
        // 1. 查询当前用户的待办任务
        List<Task> tasks = taskService.createTaskQuery()
                .taskAssignee(assignee)
                .taskNameLike("%"+query.getTaskName()+"%")
                .orderByTaskCreateTime().desc()
                .list();

        List<Map<String, Object>> tasksWithBusinessInfo = new ArrayList<>();
        System.out.println("tasks+"+tasks);
        // 新增：定义时间过滤条件
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date filterDate = null;
        try {
            filterDate = sdf.parse("2025-07-01 00:00:00");
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 2. 遍历每个任务，获取其对应的业务信息
        for (Task task : tasks) {
            // 获取流程实例ID
            String processInstanceId = task.getProcessInstanceId();
            Object approvalName = runtimeService.getVariable(processInstanceId, "approvalName");
            Object name = runtimeService.getVariable(processInstanceId, "name");
            Object applicant = runtimeService.getVariable(processInstanceId, "applicant");
            Long applicantId = null;
            try {
                if (applicant instanceof String) {
                    applicantId = Long.valueOf((String) applicant);
                } else if (applicant instanceof Long) {
                    applicantId = (Long) applicant;
                } else if (applicant != null) {
                    applicantId = Long.valueOf(applicant.toString());
                }
            } catch (NumberFormatException e) {
                System.err.println("Failed to convert applicant to Long: " + applicant);
                continue; // 或者采取其他适当措施
            }

            String userName = sysUserMapper.selectSysUserById(applicantId).getUserName().toString();
            String nickName = sysUserMapper.selectSysUserById(applicantId).getNickName();


            // 只保留创建时间大于2024年7月1日的任务
            if (filterDate != null && task.getCreateTime().after(filterDate)
                && Objects.toString(name, "").contains(Objects.toString(query.getName(), "")) &&
                Objects.toString(approvalName, "").contains(Objects.toString(query.getApprovalName(), "")) &&
                Objects.toString(task.getName(), "").contains(Objects.toString(query.getTaskName(), "")) &&
                Objects.toString(nickName, "").contains(Objects.toString(query.getNickName(), ""))&&
                    Objects.toString(userName, "").contains(Objects.toString(query.getApplicantName(), ""))
            ) {

                // 3. 组装任务与业务数据
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("taskId", task.getId());
                taskInfo.put("taskName", task.getName());
                taskInfo.put("revokeId", task.getProcessInstanceId());
                // 从流程实例中获取业务Key，这个Key通常是业务表的ID
                String businessKey = runtimeService.createProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult()
                        .getBusinessKey();

                taskInfo.put("approvalName", approvalName);
//            taskInfo.put("name",approvalName);
                taskInfo.put("createBy", userName);
                taskInfo.put("createTime", DateUtils.format(task.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
                taskInfo.put("content",approvalName);
                taskInfo.put("businessKey", businessKey);
                taskInfo.put("name",name);
                taskInfo.put("nickName", nickName);
                tasksWithBusinessInfo.add(taskInfo);
            }


        }


        Page<Map<String, Object>> page = new Page<>(query.getPage(), query.getSize());
        int startIndex = (query.getPage() - 1) * query.getSize();
        int endIndex = Math.min(startIndex + query.getSize(), tasksWithBusinessInfo.size());
        page.setRecords(tasksWithBusinessInfo.subList(startIndex, endIndex));
        page.setTotal(tasksWithBusinessInfo.size());

        return page;
    }

    //查询已完成任务
    public Page<Map<String, Object>> getUserFinishTasksWithBusinessInfo(String assignee, FlightPlanApplyQuery query) {

        // 1. 获取当前用户的已办任务
        HistoricTaskInstanceQuery queryHistory = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(assignee)
                .orderByHistoricTaskInstanceEndTime().desc()
                .finished();
        List<HistoricTaskInstance> tasks = queryHistory.list();

        List<Map<String, Object>> tasksWithBusinessInfo = new ArrayList<>();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date filterDate = null;
        try {
            filterDate = sdf.parse("2025-07-01 00:00:00");
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 2. 遍历每个任务，获取其对应的业务信息

        for (HistoricTaskInstance task : tasks) {
            // 获取流程实例ID
            String processInstanceId = task.getProcessInstanceId();

            // 从流程实例中获取业务Key，这个Key通常是业务表的ID
            HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .singleResult();
            String businessKey = historicProcessInstance.getBusinessKey();
            // 3. 组装任务与业务数据
            Map<String, Object> taskInfo = new HashMap<>();
            taskInfo.put("taskId", task.getId());
            taskInfo.put("taskName", task.getName());
            taskInfo.put("businessKey", businessKey);
            taskInfo.put("createTime", DateUtils.format(task.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));

            String approvalName = null;
            String approved =null;
            String name =null;
            String applicant =null;

            if (historicProcessInstance != null) {
                // 查询该历史流程实例下的所有历史变量实例
                List<HistoricVariableInstance> variableInstances = historyService.createHistoricVariableInstanceQuery()
                        .processInstanceId(historicProcessInstance.getId())
                        .list();

                for (HistoricVariableInstance variableInstance : variableInstances) {
                    if ("approvalOpinion".equals(variableInstance.getVariableName())) {
                        // 假设审批意见对应的变量名为approvalOpinion，根据实际情况调整
                        taskInfo.put("approvalOpinion",  variableInstance.getValue());
                    }
                    if ("approvalName".equals(variableInstance.getVariableName())) {
                        // 假设审批意见对应的变量名为approvalName，根据实际情况调整
                        approvalName = variableInstance.getValue().toString();
                        taskInfo.put("approvalName", approvalName);
                    }
                    if ("approved".equals(variableInstance.getVariableName())) {
                        // 假设审批意见对应的变量名为approvalName，根据实际情况调整
                        approved = variableInstance.getValue().toString();
                        taskInfo.put("approved", approved);
                    }
                    if ("name".equals(variableInstance.getVariableName())) {
                        // 假设审批意见对应的变量名为approvalName，根据实际情况调整
                        name = variableInstance.getValue().toString();
                        taskInfo.put("name", name);
                    }
                    if ("applicant".equals(variableInstance.getVariableName())) {
                        // 假设审批意见对应的变量名为approvalName，根据实际情况调整
                        applicant = variableInstance.getValue().toString();

                    }
                }
                //增加申请人的nickname
                String nickName  =sysUserMapper.selectSysUserById(Long.valueOf(applicant)).getNickName();
                taskInfo.put("nickName", nickName);

                String userName=sysUserMapper.selectSysUserById(Long.valueOf(applicant)).getUserName().toString();
                taskInfo.put("createBy", sysUserMapper.selectSysUserById(Long.valueOf(applicant)).getUserName().toString());
                //后期删除
                if (name==null){
                    name="aaa";
                }
                if (filterDate != null && task.getCreateTime().after(filterDate) && Objects.toString(name, "").contains(Objects.toString(query.getName(), "")) &&
                    Objects.toString(approvalName, "").contains(Objects.toString(query.getApprovalName(), "")) &&
                    Objects.toString(task.getName(), "").contains(Objects.toString(query.getTaskName(), "")) &&
                    Objects.toString(nickName, "").contains(Objects.toString(query.getNickName(), ""))&& Objects.toString(userName, "").contains(Objects.toString(query.getApplicantName(), ""))
                ) {
                    tasksWithBusinessInfo.add(taskInfo);

                }



            }

        }


        Page<Map<String, Object>> page = new Page<>(query.getPage(), query.getSize());
        int startIndex = (query.getPage() - 1) * query.getSize();
        int endIndex = Math.min(startIndex + query.getSize(), tasksWithBusinessInfo.size());
        page.setRecords(tasksWithBusinessInfo.subList(startIndex, endIndex));
        page.setTotal(tasksWithBusinessInfo.size());

        return page;
    }




    /**
     * 根据任务ID获取已办流程的各个节点处理信息及关联业务表信息
     *
     * @param taskId 任务ID
     * @return 包含任务信息、流程节点处理信息和业务信息的Map
     */
    public Map<String, Object> getCompletedTaskDetailsWithBusinessInfo(String taskId) {

        // 1. 查询任务信息
        HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery()
                .taskId(taskId)
                .singleResult();

        if (historicTaskInstance == null) {
            throw new IllegalArgumentException("任务ID不存在: " + taskId);
        }

        Map<String, Object> taskInfo = new HashMap<>();

        // 获取任务基本信息
        taskInfo.put("taskId", historicTaskInstance.getId());
        taskInfo.put("taskName", historicTaskInstance.getName());
        taskInfo.put("assignee", historicTaskInstance.getAssignee());
        taskInfo.put("startTime", historicTaskInstance.getStartTime());
        taskInfo.put("endTime", historicTaskInstance.getEndTime());

        // 2. 获取流程实例ID
        String processInstanceId = historicTaskInstance.getProcessInstanceId();

        // 3. 获取流程实例信息
        HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (historicProcessInstance != null) {
//                // 获取业务键
//                String businessKey = historicProcessInstance.getBusinessKey();
//                taskInfo.put("businessKey", businessKey);

            // 4. 获取流程定义信息
            String processDefinitionId = historicProcessInstance.getProcessDefinitionId();
            taskInfo.put("processDefinitionId", processDefinitionId);

            // 5. 获取流程节点处理信息
            List<HistoricActivityInstance> activityInstances = historyService.createHistoricActivityInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .list();

            List<Map<String, Object>> activityInfoList = new ArrayList<>();
            for (HistoricActivityInstance activityInstance : activityInstances) {
                Map<String, Object> activityInfo = new HashMap<>();
                activityInfo.put("activityId", activityInstance.getActivityId());
                activityInfo.put("activityName", activityInstance.getActivityName());
                activityInfo.put("startTime", activityInstance.getStartTime());
                activityInfo.put("endTime", activityInstance.getEndTime());
                activityInfo.put("durationInMillis", activityInstance.getDurationInMillis());

                // 6. 获取业务信息
                String businessKeyInstance = historicProcessInstance.getBusinessKey();
                if (businessKeyInstance != null) {
                    FlightPlanApply flightPlanApply = flightPlanApplyMapper.selectById(businessKeyInstance);
                    activityInfo.put("businessInfo", flightPlanApply);
                }

                activityInfoList.add(activityInfo);
            }
            taskInfo.put("activityInstances", activityInfoList);
        }


        // 返回结果
        return taskInfo;
    }



    /**
     * 根据任务ID获取已办流程的各个节点处理信息，包括处理状态、通过未通过、任务变量、处理意见及关联业务表信息
     *
     * @param taskId 任务ID
     * @return 包含任务信息、流程节点处理信息和业务信息的Map
     */
    public Map<String, Object> getCompletedTaskDetailsWithTaskId(String taskId) {

        // 1. 查询任务信息
        HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery()
                .taskId(taskId)
                .singleResult();

        if (historicTaskInstance == null) {
            throw new IllegalArgumentException("任务ID不存在: " + taskId);
        }

        Map<String, Object> taskInfo = new HashMap<>();

        // 获取任务基本信息
        taskInfo.put("taskId", historicTaskInstance.getId());
        taskInfo.put("taskName", historicTaskInstance.getName());
        taskInfo.put("assignee", historicTaskInstance.getAssignee());
        taskInfo.put("startTime", DateUtils.format(historicTaskInstance.getStartTime(),"yyyy-MM-dd HH:mm:ss"));
        taskInfo.put("endTime", DateUtils.format(historicTaskInstance.getEndTime(),"yyyy-MM-dd HH:mm:ss"));

        // 2. 获取流程实例ID
        String processInstanceId = historicTaskInstance.getProcessInstanceId();

        // 3. 获取流程实例信息
        HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (historicProcessInstance != null) {
            // 获取业务键
            String businessKey = historicProcessInstance.getBusinessKey();
            taskInfo.put("businessKey", businessKey);

            // 4. 获取流程定义信息
            String processDefinitionId = historicProcessInstance.getProcessDefinitionId();
            taskInfo.put("processDefinitionId", processDefinitionId);

            // 5. 获取流程节点处理信息
            List<HistoricActivityInstance> activityInstances = historyService.createHistoricActivityInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .orderByHistoricActivityInstanceEndTime().asc()
                    .list();

            List<Map<String, Object>> activityInfoList = new ArrayList<>();
            for (HistoricActivityInstance activityInstance : activityInstances) {
                if (activityInstance.getAssignee()!=null){
                Map<String, Object> activityInfo = new HashMap<>();
                activityInfo.put("activityId", activityInstance.getActivityId());
                activityInfo.put("activityName", activityInstance.getActivityName());

                activityInfo.put("startTime", DateUtils.format(activityInstance.getStartTime(), "yyyy-MM-dd HH:mm:ss"));
                activityInfo.put("endTime", DateUtils.format(activityInstance.getEndTime(), "yyyy-MM-dd HH:mm:ss"));
                activityInfo.put("durationInMillis", activityInstance.getDurationInMillis());

                SysUser sysUser = sysUserMapper.selectSysUserById(Long.valueOf(activityInstance.getAssignee()));
                activityInfo.put("assignee",sysUser.getUserName());

                if (historicProcessInstance != null) {
                    // 查询该历史流程实例下的所有历史变量实例
                    List<HistoricVariableInstance> variableInstances = historyService.createHistoricVariableInstanceQuery()
                            .processInstanceId(historicProcessInstance.getId())
                            .list();

                    for (HistoricVariableInstance variableInstance : variableInstances) {
                        if ("approvalOpinion".equals(variableInstance.getVariableName())) {
                            // 假设审批意见对应的变量名为approvalComment，根据实际情况调整
                            activityInfo.put("approvalOpinion",  variableInstance.getValue());
                        }
                        if ("approved".equals(variableInstance.getVariableName())) {
                            // 假设审批意见对应的变量名为approvalComment，根据实际情况调整
                            activityInfo.put("approved", variableInstance.getValue().toString());
                        }
                    }


                    activityInfoList.add(activityInfo);
                }
                }
                taskInfo.put("activityInstances", activityInfoList);
            }

        }
            // 返回结果
            return taskInfo;

    }










}
