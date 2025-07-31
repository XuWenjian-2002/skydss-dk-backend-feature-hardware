package com.skydss.module.skydssactiviti.flightmanage.controller;


import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.module.skydssactiviti.flightmanage.entity.AircraftOperator;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import com.skydss.module.skydssactiviti.flightmanage.query.AircraftOperatorQuery;
import com.skydss.module.skydssactiviti.flightmanage.service.IAircraftOperatorService;
import com.skydss.module.skydssactiviti.approvalmanage.service.IApprovalService;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyService;
import com.skydss.module.skydssactiviti.flightmanage.service.IFlightPlanApplyApprovalService;
import com.skydss.module.skydssactiviti.utils.SecurityUtil;
import com.skydss.system.api.RemoteDataCenterService;
import com.skydss.system.api.domain.AircraftQuery;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 飞行活动申请 前端控制器
 *
 * @author YLP
 * @date 2024-09-20
 */
@RestController
@RequestMapping("/tasks")
public class FlightPlanApplyApprovalController extends BaseController {
    @Autowired
    private SecurityUtil securityUtil;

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
     * 飞行活动申请：查询aircraft_operator列表
     */
    @PostMapping("/operatorList")
    public AjaxResult listByAircraftOperatorQuery(@RequestBody AircraftOperatorQuery aircraftOperatorQuery){
        return success(aircraftOperatorService.getAircraftOperatorsPageByAircraftOperatorQuery(aircraftOperatorQuery));
    }

    /**
     * 飞行活动申请：选择操控员后根据一串ID筛选操控员，获取列表信息
     */

    @GetMapping("/operatorIds/{ids}")
    public AjaxResult getByOperatorIds(@PathVariable("ids") String[] ids){
        List<AircraftOperator> aircrafts = aircraftOperatorService.getBaseMapper().selectBatchIds(Arrays.asList(ids));
        return success(aircrafts);
    }


    /**
     * 飞行活动申请：获取航空器列表信息
     */
    @PostMapping("/aircraftList")
    public AjaxResult getInfoPage(@RequestBody AircraftQuery query){

        return  remoteDataCenterService.getInfoPage(query);
    }


    /**
     * 飞行活动申请：根据一串ID筛选航空器
     */
    @GetMapping("/aircraftIds/{ids}")
    public AjaxResult getByIds(@PathVariable("ids") String[] ids){
        return remoteDataCenterService.getByIds(ids);
    }



    /**
     * 保存飞行活动申请申请流程
     */
    @Log(title = "flight_plan_apply申请", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public AjaxResult saveAirspaceProcess(@RequestBody FlightPlanApply flightPlanApply) {
        return  success(flightPlanApplyApprovalService.save(flightPlanApply));
    }


    /**
     * 启动飞行活动申请申请流程
     */
    @Log(title = "flight_plan_apply申请", businessType = BusinessType.INSERT)
    @PostMapping("/start")
    public AjaxResult startAirspaceProcess(@RequestBody FlightPlanApply flightPlanApply) {

//        return  success(flightPlanApplyApprovalService.start(flightPlanApply));
        return  success(flightPlanApplyApprovalService.startFlightPlanApply(flightPlanApply));
    }





    /**
     * 执行审批操作
     */
    @PostMapping("/complete")
    public AjaxResult completeTask(String taskId, String approvalOpinion,boolean approved, FlightPlanApply flightPlanApply) {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        securityUtil.logInAs(sysUser.getUserName());
        flightPlanApplyService.updateFlightPlanApply(flightPlanApply);
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("approvalOpinion", approvalOpinion);
        taskService.complete(taskId, variables);
        return success("任务已完成，审批结果：" + (approved ? "通过" : "拒绝"));
    }

    /**
     * 根据bussinessKey ID获取已办待办流程的各个节点处理信息
     */
    @PostMapping("/getTaskDetailsWithBusinessKey")
    public AjaxResult getTaskDetailsWithBusinessKey(String businessKey) {

        return  success(flightPlanApplyApprovalService.getTaskDetailsWithBusinessKey(businessKey));
    }



}
