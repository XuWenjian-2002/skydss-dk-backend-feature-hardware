package com.skydss.module.skydssactiviti.airspacemanage.service;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAircraftMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyAirspaceMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyMapper;
import com.skydss.module.skydssactiviti.flightmanage.mapper.FlightPlanApplyOperatorMapper;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.RemoteManageService;
import com.skydss.system.api.domain.AirspaceRoute;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class IAirChannelApprovalService {

    @Autowired
    private TaskService taskService;


    @Autowired
    private RuntimeService runtimeService;


    @Autowired
    private HistoryService historyService;

    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    private RemoteManageService remoteManageService;



    public String start(AirspaceRoute airspaceRoute)
    {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());
        String applicant =sysUser.getUserId().toString();
        String supervisor = "new_supervisor_id"; // 修改审批人员账号为 new_supervisor_id

        Map<String, Object> variables = new HashMap<>();
        variables.put("applicant", applicant);
        variables.put("supervisor", supervisor);

        String id =null;
        if (airspaceRoute.getId()==null){
            id= remoteManageService.getAdd(airspaceRoute);
        }else {
            remoteManageService.edit(airspaceRoute);
        }

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("airchannel",id, variables);

        // 开始审批，设置审批名字为"飞行活动申请"
        if (processInstance!= null) {
            runtimeService.setVariable(processInstance.getId(), "approvalName", "航道申请");
            runtimeService.setVariable(processInstance.getId(), "name", airspaceRoute.getName());
        }

        return "航道申请流程已启动，已创建审批"+processInstance.getId();

    }


}
