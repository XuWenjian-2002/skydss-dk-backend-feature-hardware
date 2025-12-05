package com.skydss.module.skydssactiviti.airspacemanage.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyAircraft;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyAirspace;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApplyOperator;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAircraftMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAirspaceMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.RemoteManageService;
import com.skydss.system.api.domain.AirspaceLine;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class IAirLineApprovalService {

    @Autowired
    private TaskService taskService;


    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private FlightPlanApplyMapper flightPlanApplyMapper;




    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    private RemoteManageService remoteManageService;




    public String start(AirspaceLine airspaceLine)
    {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());
        String applicant =sysUser.getUserId().toString();
        String supervisor = "new_supervisor_id"; // 修改审批人员账号为 new_supervisor_id

        Map<String, Object> variables = new HashMap<>();
        variables.put("applicant", applicant);
        variables.put("supervisor", supervisor);

        String id = null;

        if(airspaceLine.getId()==null){
            id = remoteManageService.getAdd(airspaceLine);
        }else {
            remoteManageService.edit(airspaceLine);
        }

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("airline",id,variables);

        // 开始审批，设置审批名字为"飞行活动申请"
        if (processInstance!= null) {
            runtimeService.setVariable(processInstance.getId(), "approvalName", "航线申请");
            runtimeService.setVariable(processInstance.getId(), "name", airspaceLine.getName());
        }

        System.out.println("processInstanceId:"+processInstance.getId());


        return "航线申请流程已启动，已创建审批"+processInstance.getId();

    }


}
