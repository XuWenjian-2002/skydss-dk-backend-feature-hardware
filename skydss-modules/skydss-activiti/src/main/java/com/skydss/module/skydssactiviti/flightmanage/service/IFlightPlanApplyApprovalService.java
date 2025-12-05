package com.skydss.module.skydssactiviti.flightmanage.service;

import cn.hutool.http.useragent.UserAgentUtil;
import com.alibaba.fastjson2.util.DateUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.entity.*;
import com.skydss.module.skydssactiviti.flightmanage.mapper.*;
import com.skydss.module.skydssactiviti.flightmanage.query.FlightPlanApplyQuery;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricTaskInstanceQuery;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Transactional
public class IFlightPlanApplyApprovalService  {

    @Autowired
    private TaskService taskService;


    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private FlightPlanApplyMapper flightPlanApplyMapper;

    @Autowired
    private IFlightPlanApplyService flightPlanApplyService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private FlightPlanApplyAircraftMapper flightPlanApplyAircraftMapper;

    @Autowired
    private FlightPlanApplyOperatorMapper flightPlanApplyOperatorMapper;

    @Autowired
    private FlightPlanApplyAirspaceMapper flightPlanApplyAirspaceMapper;

    @Autowired
    private SecurityUtil securityUtil;
    @Autowired
    private SysUserMapper sysUserMapper;

    public String save(FlightPlanApply flightPlanApply){
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());

        StringBuilder sb = new StringBuilder();
        for(String str : flightPlanApply.getInvolveActivities()){
            sb.append(str+",");
        }
        flightPlanApply.setInvolveTheFollowingActivities(sb.toString());

        if (flightPlanApply.getId().isEmpty()){
            flightPlanApplyService.saveFlightPlanApply(flightPlanApply);
        }else {
            flightPlanApplyService.updateFlightPlanApply(flightPlanApply);
        }

        QueryWrapper<FlightPlanApplyAircraft> wrapper = new QueryWrapper<>();
        wrapper.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyAircraftMapper.delete(wrapper);

        //关联航空器表
        for (String aircraftId :flightPlanApply.getAircraftIds()){
            FlightPlanApplyAircraft flightPlanApplyAircraft = new FlightPlanApplyAircraft();
            flightPlanApplyAircraft.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAircraft.setAircraftId(aircraftId);
            flightPlanApplyAircraftMapper.insert(flightPlanApplyAircraft);
        }

        QueryWrapper<FlightPlanApplyOperator> wrapperOperator = new QueryWrapper<>();
        wrapperOperator.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyOperatorMapper.delete(wrapperOperator);
        //关联操作员表
        for(String operatorId : flightPlanApply.getOperatorIds()){
            FlightPlanApplyOperator flightPlanApplyOperator = new FlightPlanApplyOperator();
            flightPlanApplyOperator.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyOperator.setAircraftOparatorId(operatorId);
            flightPlanApplyOperatorMapper.insert(flightPlanApplyOperator);
        }

        QueryWrapper<FlightPlanApplyAirspace> wrapperAirspace = new QueryWrapper<>();
        wrapperAirspace.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyAirspaceMapper.delete(wrapperAirspace);
        //关联机场表
        for (String airspace_ids :flightPlanApply.getAirspaceIds()){
            FlightPlanApplyAirspace flightPlanApplyAirspace = new FlightPlanApplyAirspace();
            flightPlanApplyAirspace.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAirspace.setAirspaceId(airspace_ids);
            flightPlanApplyAirspaceMapper.insert(flightPlanApplyAirspace);
        }

        return "保存成功";
    }

    public String start(FlightPlanApply flightPlanApply)
    {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());
        String applicant =sysUser.getUserId().toString();
        String supervisor = "1";


        StringBuilder sb = new StringBuilder();
        for(String str : flightPlanApply.getInvolveActivities()){
            sb.append(str+",");
        }
        flightPlanApply.setInvolveTheFollowingActivities(sb.toString());

        if (flightPlanApply.getId().isEmpty()){
            flightPlanApplyService.saveFlightPlanApply(flightPlanApply);
        }else {
            flightPlanApplyService.updateFlightPlanApply(flightPlanApply);
        }


        QueryWrapper<FlightPlanApplyAircraft> wrapper = new QueryWrapper<>();
        wrapper.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyAircraftMapper.delete(wrapper);

        //关联航空器表
        for (String aircraftId :flightPlanApply.getAircraftIds()){
            FlightPlanApplyAircraft flightPlanApplyAircraft = new FlightPlanApplyAircraft();
            flightPlanApplyAircraft.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAircraft.setAircraftId(aircraftId);
            flightPlanApplyAircraftMapper.insert(flightPlanApplyAircraft);
        }

        QueryWrapper<FlightPlanApplyOperator> wrapperOperator = new QueryWrapper<>();
        wrapperOperator.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyOperatorMapper.delete(wrapperOperator);
        //关联操作员表
        for(String operatorId : flightPlanApply.getOperatorIds()){
            FlightPlanApplyOperator flightPlanApplyOperator = new FlightPlanApplyOperator();
            flightPlanApplyOperator.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyOperator.setAircraftOparatorId(operatorId);
            flightPlanApplyOperatorMapper.insert(flightPlanApplyOperator);
        }

        QueryWrapper<FlightPlanApplyAirspace> wrapperAirspace = new QueryWrapper<>();
        wrapperAirspace.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyAirspaceMapper.delete(wrapperAirspace);
        //关联机场表
        for (String airspace_ids :flightPlanApply.getAirspaceIds()){
            FlightPlanApplyAirspace flightPlanApplyAirspace = new FlightPlanApplyAirspace();
            flightPlanApplyAirspace.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAirspace.setAirspaceId(airspace_ids);

            flightPlanApplyAirspaceMapper.insert(flightPlanApplyAirspace);
        }

        String businessKey = flightPlanApply.getId();

        Map<String, Object> variables = new HashMap<>();
        variables.put("applicant", applicant);
        variables.put("supervisor", supervisor);

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("test", businessKey,variables);

        // 开始审批，设置审批名字为"飞行活动申请"
        if (processInstance!= null) {
            runtimeService.setVariable(processInstance.getId(), "approvalName", "飞行活动申请");
            runtimeService.setVariable(processInstance.getId(), "color", "purple");
        }

        System.out.println("processInstanceId:"+processInstance.getId());
        // 获取当前流程实例下的第一个任务
        Task currentTask = taskService.createTaskQuery()
                .processInstanceId(processInstance.getId())
                .singleResult();

        if (currentTask == null) {
            throw new RuntimeException("未找到任何任务");
        }

        Map<String, Object> variables2 = new HashMap<>();
        variables2.put("approved", true);

        variables2.put("approvalOpinion", "同意");
        // 使用正确任务ID完成任务
        taskService.complete(currentTask.getId(), variables2);

        return "飞行活动申请流程已启动，已创建审批"+processInstance.getId();

    }




    public String startFlightPlanApply(FlightPlanApply flightPlanApply)
    {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());
        String applicant =sysUser.getUserId().toString();
        String supervisor = "1";


        StringBuilder sb = new StringBuilder();
        for(String str : flightPlanApply.getInvolveActivities()){
            sb.append(str+",");
        }
        flightPlanApply.setInvolveTheFollowingActivities(sb.toString());

        if (flightPlanApply.getId().isEmpty()){
            flightPlanApplyService.saveFlightPlanApply(flightPlanApply);
        }else {
            flightPlanApplyService.updateFlightPlanApply(flightPlanApply);
        }


        QueryWrapper<FlightPlanApplyAircraft> wrapper = new QueryWrapper<>();
        wrapper.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyAircraftMapper.delete(wrapper);

        //关联航空器表
        for (String aircraftId :flightPlanApply.getAircraftIds()){
            FlightPlanApplyAircraft flightPlanApplyAircraft = new FlightPlanApplyAircraft();
            flightPlanApplyAircraft.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAircraft.setAircraftId(aircraftId);
            flightPlanApplyAircraftMapper.insert(flightPlanApplyAircraft);
        }

        QueryWrapper<FlightPlanApplyOperator> wrapperOperator = new QueryWrapper<>();
        wrapperOperator.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyOperatorMapper.delete(wrapperOperator);
        //关联操作员表
        for(String operatorId : flightPlanApply.getOperatorIds()){
            FlightPlanApplyOperator flightPlanApplyOperator = new FlightPlanApplyOperator();
            flightPlanApplyOperator.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyOperator.setAircraftOparatorId(operatorId);
            flightPlanApplyOperatorMapper.insert(flightPlanApplyOperator);
        }

        QueryWrapper<FlightPlanApplyAirspace> wrapperAirspace = new QueryWrapper<>();
        wrapperAirspace.eq("flight_plan_apply_id",flightPlanApply.getId());
        flightPlanApplyAirspaceMapper.delete(wrapperAirspace);
        //关联机场表
        for (String airspace_ids :flightPlanApply.getAirspaceIds()){
            FlightPlanApplyAirspace flightPlanApplyAirspace = new FlightPlanApplyAirspace();
            flightPlanApplyAirspace.setFlightPlanApplyId(flightPlanApply.getId());
            flightPlanApplyAirspace.setAirspaceId(airspace_ids);

            flightPlanApplyAirspaceMapper.insert(flightPlanApplyAirspace);
        }

        String businessKey = flightPlanApply.getId();

        Map<String, Object> variables = new HashMap<>();
        variables.put("applicant", applicant);
        variables.put("supervisor", supervisor);

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("flightplan", businessKey,variables);

        // 开始审批，设置审批名字为"飞行活动申请"
        if (processInstance!= null) {
            runtimeService.setVariable(processInstance.getId(), "approvalName", "飞行活动申请");
            runtimeService.setVariable(processInstance.getId(), "name", flightPlanApply.getName());
        }

        System.out.println("processInstanceId:"+processInstance.getId());

        return "飞行活动申请流程已启动，已创建审批"+processInstance.getId();

    }



    /**
     * 根据bussinessKey ID获取已办待办流程的各个节点处理信息
     *
     * @param businessKey 业务id
     * @return 包含任务信息、流程节点处理信息的Map
     */
    public List<Map<String, Object>> getTaskDetailsWithBusinessKey(String businessKey) {

        List<Map<String, Object>> tasksWithBusinessInfo = new ArrayList<>();
        // 1. 查询待办任务
        List<Task> pendingTasks = taskService.createTaskQuery()
                .processInstanceBusinessKey(businessKey)
                .list();

        if (pendingTasks!=null){

            // 2. 遍历每个任务，获取其对应的业务信息
            for (Task task : pendingTasks) {
                // 获取流程实例ID
                String processInstanceId = task.getProcessInstanceId();
                // 3. 组装任务与业务数据
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("taskName", task.getName());
                String userName = sysUserMapper.selectSysUserById(Long.valueOf(task.getAssignee())).getUserName();
                taskInfo.put("assignee", userName);
                taskInfo.put("processInstanceId", processInstanceId);
//                Object approvalOpinion = runtimeService.getVariable(processInstanceId, "approvalOpinion");
                taskInfo.put("approvalOpinion", "无");
                taskInfo.put("createTime", DateUtils.format(task.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
                tasksWithBusinessInfo.add(taskInfo);

        }





        // 2. 查询已办任务
        List<HistoricTaskInstance> completedTasks = historyService.createHistoricTaskInstanceQuery()
                .processInstanceBusinessKey(businessKey)
                .finished()
                .list();

        if (completedTasks!=null){

            for (HistoricTaskInstance task : completedTasks) {
                // 获取流程实例ID
                String processInstanceId = task.getProcessInstanceId();

                // 从流程实例中获取业务Key，这个Key通常是业务表的ID
                HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();

                // 3. 组装任务与业务数据
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("taskId", task.getId());
                taskInfo.put("taskName", task.getName());
                String userName = sysUserMapper.selectSysUserById(Long.valueOf(task.getAssignee())).getUserName();
                taskInfo.put("assignee", userName);
                taskInfo.put("createTime", DateUtils.format(task.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));

                String approved =null;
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

                        if ("approved".equals(variableInstance.getVariableName())) {
                            // 假设审批意见对应的变量名为approvalName，根据实际情况调整
                            approved = variableInstance.getValue().toString();
                            taskInfo.put("approved", approved);
                        }
                    }

                }
                tasksWithBusinessInfo.add(taskInfo);
            }

        }



    }
        return tasksWithBusinessInfo;


}


}
