package com.skydss.flightservice.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.flightservice.domain.FlightServiceTemplateData;
import com.skydss.flightservice.domain.dto.TaskExecutionPlanData;
import com.skydss.flightservice.domain.entity.*;
import com.skydss.flightservice.domain.enums.FlightServiceApproveStatuEnum;
import com.skydss.flightservice.domain.enums.FlightServiceStatuEnum;
import com.skydss.flightservice.domain.enums.TaskExecutionStatuEnum;
import com.skydss.flightservice.domain.form.*;
import com.skydss.flightservice.domain.request.DroneAirlineChangeRequest;
import com.skydss.flightservice.domain.vo.*;
import com.skydss.flightservice.mapper.*;
import com.skydss.flightservice.service.IFlightControlService;
import com.skydss.flightservice.service.IFlightServiceTaskService;
import com.skydss.flightservice.service.ITaskExecutionPlanService;
import com.skydss.system.api.ActivitiFeignClient;
import com.skydss.system.api.RemoteUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 飞行服务任务主表
 *
 * @author yjh 
 * @since 2025-07-04
 */
@Slf4j
@Service
public class FlightServiceTaskServiceImpl extends ServiceImpl<FlightServiceTaskMapper, FlightServiceTaskEntity> implements IFlightServiceTaskService {

    @Autowired
    private FlightServiceTaskMapper flightServiceTaskMapper;

    @Autowired
    private TaskExecutionPlanMapper taskExecutionPlanMapper;

    @Autowired
    private TaskAirlinePointMapper taskAirlinePointMapper;

    @Autowired
    private AirlineMapper airlineMapper;

    @Autowired
    private DroneMapper droneMapper;

    @Autowired
    private InspectionMapper inspectionMapper;

    @Autowired
    private ActivitiFeignClient activitiFeignClient;

    @Autowired
    private ITaskExecutionPlanService taskExecutionPlanService;

    @Autowired
    private IFlightControlService flightControlService;

    @Autowired
    private RemoteUserService remoteUserService;

    private static final DateTimeFormatter YYYY_MM_DD_HH_MM = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public static final int TIME_CONFLICT_INTERVAL = 30;

    // 飞行速度：15米/秒
    private static final double FLIGHT_SPEED_M_PER_S = 15.0;

    @Override
    public String validateAirlineTime(AirlineTimeForm form) {
        Integer airlineId = form.getAirlineId();
        //检查航线是否存在且启用
        AirlineEntity airline = airlineMapper.selectById(airlineId);
        if (airline == null) {
            return "航线不存在";
        }
        if (airline.getStatus() != 1) {
            return "航线未启用";
        }
        form.setAirlineName(airline.getName());

        // 计算飞行一个来回的总距离（米）
        double airlineRoundTripDistance  = airline.getDistance() == null ? 0.0 : airline.getDistance() * 2;
        form.setAirlineRoundTripDistance(airlineRoundTripDistance);

        // 验证执行时间点是否合理
        return validateExecutionTimes(form);
    }

    @Override
    public AjaxResult queryAvailableDrones(AirlineTimeForm form) {

        // 验证航线时间
        String validateAirlineTime = validateAirlineTime(form);
        if (null != validateAirlineTime) {
            return AjaxResult.error(validateAirlineTime);
        }

        // 获取所有的计划执行时间点
        List<LocalDateTime> allPlanExecTimePoints = form.getAllPlanExecTimePoints();

        List<DroneVO> availableDrones = new ArrayList<>();

        // 获取所有无人机列表
        LambdaQueryWrapper<DroneEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DroneEntity::getStatus, "1");
        List<DroneEntity> allDrones = droneMapper.selectList(queryWrapper);

        // 一次性查询所有无人机及其待执行的计划
        List<TaskExecutionPlanEntity> allDronesAndPlans  = taskExecutionPlanMapper.selectAllDronesAndTaskExecutionPlans();
        Map<Integer, List<TaskExecutionPlanEntity>> groupedByDroneId = allDronesAndPlans.stream()
                .collect(Collectors.groupingBy(TaskExecutionPlanEntity::getDroneId));

        for (DroneEntity drone : allDrones) {
            // 获取该无人机的已存在的执行计划
            List<TaskExecutionPlanEntity> existingPlans = groupedByDroneId.getOrDefault(drone.getId().intValue(), new ArrayList<>());

            // 检查无人机时间冲突
            String timeConflictResult = checkDroneTimeConflict(form, allPlanExecTimePoints, existingPlans);
            // 如果没有时间冲突，则将该无人机添加到可用无人机列表中
            if (null == timeConflictResult) {
                availableDrones.add(new DroneVO(drone));
            }
        }

        return AjaxResult.success(availableDrones);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String publishFlightService(FlightServicePublishForm form, Long userId) {

        // 验证航线时间
        String validateAirlineTime = validateAirlineTime(form);
        if (null != validateAirlineTime) {
            return validateAirlineTime;
        }

        // 获取所有的计划执行时间点
        List<LocalDateTime> allPlanExecTimePoints = form.getAllPlanExecTimePoints();

        // 查询该无人机的已存在的执行计划
        Integer droneId = form.getDroneId();
        List<TaskExecutionPlanEntity> existingPlans = taskExecutionPlanMapper.selectTaskExecutionPlanByDroneId(droneId);

        // 检查无人机时间冲突
        String timeConflictResult = checkDroneTimeConflict(form, allPlanExecTimePoints, existingPlans);
        if (null != timeConflictResult) {
            return timeConflictResult;
        }

        // 保存主表信息
        FlightServiceTaskEntity flightServiceTaskEntity = convertToTaskEntity(form, userId);
        flightServiceTaskMapper.insert(flightServiceTaskEntity);
        Integer flightServiceTaskId = flightServiceTaskEntity.getId();

        // 生成执行计划
        List<TaskExecutionPlanEntity> plans = generateExecutionPlans(flightServiceTaskId, allPlanExecTimePoints, form);
        for (TaskExecutionPlanEntity plan : plans) {
            taskExecutionPlanMapper.insert(plan);
        }

        // 保存航点信息
        List<TaskAirlinePointEntity> taskAirlinePointEntities = convertToPointEntities(flightServiceTaskId, form);
        for (TaskAirlinePointEntity taskAirlinePointEntity : taskAirlinePointEntities) {
            System.out.println(taskAirlinePointEntity.getSequence());
            taskAirlinePointMapper.insert(taskAirlinePointEntity);
        }

        // 启动飞行服务审批流程
        try {
            Map<String, Object> flightServiceInfo = new HashMap<>();
            flightServiceInfo.put("id", flightServiceTaskId);
            flightServiceInfo.put("name", form.getName());

            AjaxResult result = activitiFeignClient.startFlightServiceApproval(flightServiceInfo);
            // 检查外层响应
            if (result == null || !result.isSuccess()) {
                log.error("启动飞行服务审批流程失败，任务ID：{}，错误信息：{}",
                        flightServiceTaskId, result != null ? result.get("msg").toString() : "无响应");
                throw new RuntimeException("启动审批流程失败");
            }

            // 获取内层数据
            Map<String, Object> dataMap = (Map<String, Object>) result.get("data");
            if (dataMap == null) {
                log.error("启动飞行服务审批流程返回数据为空，任务ID：{}", flightServiceTaskId);
                throw new RuntimeException("启动审批流程失败");
            }

            // 获取流程实例ID
            String processInstanceId = (String) dataMap.get("processInstanceId");
            if (processInstanceId == null || processInstanceId.isEmpty()) {
                log.error("启动飞行服务审批流程未返回流程实例ID，任务ID：{}", flightServiceTaskId);
                throw new RuntimeException("启动审批流程失败");
            }
            log.info("飞行服务审批流程已启动，任务ID：{}，流程实例ID：{}", flightServiceTaskId, processInstanceId);

        } catch (Exception e) {
            // 记录异常日志
            log.error("调用流程引擎服务异常，任务ID：{}", flightServiceTaskId, e);
            // 重新抛出异常触发事务回滚
            throw new RuntimeException("系统内部错误，请稍后重试", e);
        }

        return null;
    }

    @Override
    public String saveFlightServiceTemplate(FlightServiceTemplateForm form, Long userId) {
        // 验证航线时间
        String validateAirlineTime = validateAirlineTime(form);
        if (validateAirlineTime != null) {
            return validateAirlineTime;
        }

        DroneEntity droneEntity = droneMapper.selectById(form.getDroneId());

        FlightServiceTemplateData flightServiceTemplateData = new FlightServiceTemplateData();
        flightServiceTemplateData.setAirlineId(form.getAirlineId());
        flightServiceTemplateData.setAirlineName(form.getAirlineName());
        flightServiceTemplateData.setExecutionDateRange(form.getExecutionDateRange());
        flightServiceTemplateData.setExecutionPolicy(form.getExecutionPolicy());
        flightServiceTemplateData.setWeekDays(form.getWeekDays());
        flightServiceTemplateData.setMonthDays(form.getMonthDays());
        flightServiceTemplateData.setTimePoints(form.getTimePoints());
        flightServiceTemplateData.setDroneId(form.getDroneId());
        flightServiceTemplateData.setDroneName(droneEntity.getName());
        flightServiceTemplateData.setSupervisorId(form.getSupervisorId());
        flightServiceTemplateData.setPoints(form.getPoints());
        flightServiceTemplateData.setTaskModule(form.getTaskModule());

        InspectionEntity inspectionEntity = new InspectionEntity();
        inspectionEntity.setName(form.getTempName());
        inspectionEntity.setCode(form.getTempCode());
        inspectionEntity.setObjective(form.getTempObjective());
        inspectionEntity.setTempData(JSONObject.toJSONString(flightServiceTemplateData));
        inspectionEntity.setStatus(1);
        inspectionEntity.setCreateBy(userId);
        inspectionEntity.setCreateTime(LocalDateTime.now());
        inspectionEntity.setUpdateBy(userId);
        inspectionEntity.setUpdateTime(LocalDateTime.now());
        int insert = inspectionMapper.insert(inspectionEntity);
        if (insert <= 0) {
            return "数据存储失败";
        }
        return null;
    }

    @Override
    public String updateFlightServiceTemplate(FlightServiceTemplateUpdateForm form, Long userId) {
        // 验证航线时间
        String validateAirlineTime = validateAirlineTime(form);
        if (validateAirlineTime != null) {
            return validateAirlineTime;
        }

        // 查询要修改的模板
        InspectionEntity inspectionEntity = inspectionMapper.selectById(form.getId());
        if (inspectionEntity == null) {
            return "模板不存在";
        }

        FlightServiceTemplateData flightServiceTemplateData = new FlightServiceTemplateData();
        flightServiceTemplateData.setAirlineId(form.getAirlineId());
        flightServiceTemplateData.setExecutionPolicy(form.getExecutionPolicy());
        flightServiceTemplateData.setWeekDays(form.getWeekDays());
        flightServiceTemplateData.setMonthDays(form.getMonthDays());
        flightServiceTemplateData.setTimePoints(form.getTimePoints());
        flightServiceTemplateData.setDroneId(form.getDroneId());
        flightServiceTemplateData.setSupervisorId(form.getSupervisorId());
        flightServiceTemplateData.setPoints(form.getPoints());

        inspectionEntity.setName(form.getTempName());
        inspectionEntity.setCode(form.getTempCode());
        inspectionEntity.setObjective(form.getTempObjective());
        inspectionEntity.setTempData(JSONObject.toJSONString(flightServiceTemplateData));
        inspectionEntity.setUpdateBy(userId);
        inspectionEntity.setUpdateTime(LocalDateTime.now());

        int update = inspectionMapper.updateById(inspectionEntity);
        if (update <= 0) {
            return "数据更新失败";
        }
        return null;
    }

    @Override
    public NewFlightServiceTaskVO getFlightServiceTaskById(Integer id) {
        FlightServiceTaskVO flightServiceTaskVO = flightServiceTaskMapper.selectFlightServiceTaskWithDetails(id);
        List<TaskAirlinePointVO>  taskAirlinePoints =convertToVOList(flightServiceTaskVO.getTaskAirlinePoints());
        NewFlightServiceTaskVO newFlightServiceTaskVO =new NewFlightServiceTaskVO();
        newFlightServiceTaskVO.setAirline(flightServiceTaskVO.getAirline());
        newFlightServiceTaskVO.setSupervisorId(flightServiceTaskVO.getSupervisorId());
        newFlightServiceTaskVO.setTaskExecutionPlans(flightServiceTaskVO.getTaskExecutionPlans());
        newFlightServiceTaskVO.setTaskAirlinePoints(taskAirlinePoints); // 假设taskAirlinePoints来自原VO
        newFlightServiceTaskVO.setAirlineName(flightServiceTaskVO.getAirlineName());
        newFlightServiceTaskVO.setDroneSn(flightServiceTaskVO.getDroneSn());
        newFlightServiceTaskVO.setTimePoints(flightServiceTaskVO.getTimePoints());
        newFlightServiceTaskVO.setId(flightServiceTaskVO.getId());
        newFlightServiceTaskVO.setName(flightServiceTaskVO.getName());
        newFlightServiceTaskVO.setTaskModule(flightServiceTaskVO.getTaskModule());
        newFlightServiceTaskVO.setTempId(flightServiceTaskVO.getTempId());
        newFlightServiceTaskVO.setAirlineId(flightServiceTaskVO.getAirlineId());
        newFlightServiceTaskVO.setDroneId(flightServiceTaskVO.getDroneId());
        newFlightServiceTaskVO.setExecutionPolicy(flightServiceTaskVO.getExecutionPolicy());
        newFlightServiceTaskVO.setWeekDays(flightServiceTaskVO.getWeekDays());
        newFlightServiceTaskVO.setMonthDays(flightServiceTaskVO.getMonthDays());
        newFlightServiceTaskVO.setApproveStatus(flightServiceTaskVO.getApproveStatus());
        newFlightServiceTaskVO.setStatus(flightServiceTaskVO.getStatus());
        newFlightServiceTaskVO.setStatusDescription(flightServiceTaskVO.getStatusDescription());
        newFlightServiceTaskVO.setCreateTime(flightServiceTaskVO.getCreateTime());

        // 获取返回结果
        AjaxResult result = remoteUserService.getInfo(flightServiceTaskVO.getCreateBy());
        // 从 data 中获取 userName
        String userName = null;
        String nickName = null;
        if (result != null && result.get("data") != null) {
            Object data = result.get("data");
            if (data instanceof Map) {
                Map<String, Object> dataMap = (Map<String, Object>) data;
                userName = (String) dataMap.get("userName");
                nickName = (String) dataMap.get("nickName");
            }
        }

        newFlightServiceTaskVO.setCreateBy(userName);
        newFlightServiceTaskVO.setNickName(nickName);
        newFlightServiceTaskVO.setUpdateTime(flightServiceTaskVO.getUpdateTime());
        newFlightServiceTaskVO.setUpdateBy(flightServiceTaskVO.getUpdateBy());

        if (flightServiceTaskVO == null) {
            return null;
        }
        newFlightServiceTaskVO.getAirline().setMetadata(JSONObject.parseObject(flightServiceTaskVO.getAirline().getMetadataStr()));
        return newFlightServiceTaskVO;
    }

    // Entity 转 VO 的核心方法
    public List<TaskAirlinePointVO> convertToVOList(List<TaskAirlinePointEntity> entityList) {
        return entityList.stream().map(entity -> {
            TaskAirlinePointVO vo = new TaskAirlinePointVO();
            // 复制其他字段（可使用 BeanUtils 简化）
            vo.setId(entity.getId());
            vo.setFlightServiceTaskId(entity.getFlightServiceTaskId());
            vo.setAirlineId(entity.getAirlineId());
            vo.setSequence(entity.getSequence());
            vo.setSpeed(entity.getSpeed());

            // 关键步骤：解析 actions 字符串为 List<TypeCodeDTO>
            String actionsStr = entity.getActions().toString();
            if (actionsStr != null && !actionsStr.isEmpty()) {
                // 用 fastjson 解析字符串为目标集合
                List<TypeCodeDTO> actionsList = JSON.parseObject(
                        actionsStr,
                        new TypeReference<List<TypeCodeDTO>>() {}
                );
                vo.setActions(actionsList);
            }

            return vo;
        }).collect(Collectors.toList());
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateFlightServiceApproveStatus(FlightServiceApproveStatusForm form, Long userId) {
        FlightServiceTaskEntity flightServiceTaskEntity = flightServiceTaskMapper.selectById(form.getId());
        if (flightServiceTaskEntity == null) {
            return "飞行服务任务不存在";
        }
        flightServiceTaskEntity.setApproveStatus(form.getApproveStatus());
        flightServiceTaskEntity.setUpdateBy(userId);
        flightServiceTaskEntity.setUpdateTime(LocalDateTime.now());
        int update = flightServiceTaskMapper.updateById(flightServiceTaskEntity);
        if (update <= 0) {
            return "审批状态更新失败";
        }

        // 当飞行服务审批通过时，更新对应的任务执行计划状态为待执行
        if (form.getApproveStatus() == FlightServiceApproveStatuEnum.APPROVED.getCode()) {
            int rows = updateStatusByFlightServiceTaskId(form.getId(), TaskExecutionStatuEnum.PENDING.getCode(), null);

            if (rows <= 0) {
                return "更新任务执行计划状态失败";
            }
            List<TaskExecutionPlanData> taskExecutionPlanData = taskExecutionPlanService.selectTaskExecutionPlanData(LocalDate.now(), form.getId());

            for (TaskExecutionPlanData plan : taskExecutionPlanData) {

                LocalDateTime planExecTime = plan.getPlanExecTime();
                LocalDateTime now = LocalDateTime.now();
                // 判断计划执行时间是否在当前时间之前两分钟
                if (planExecTime.isAfter(now.minusMinutes(2))) {
                    DroneAirlineChangeRequest request = new DroneAirlineChangeRequest();
                    request.setSn(plan.getControlBoxSn());
                    request.setTaskExecutionPlanId(plan.getTaskExecutionPlanId());
                    request.setPlanExecTime(plan.getPlanExecTime());
                    request.setPlanLineData(plan.getPlanLineData());
                    String result = flightControlService.droneAirlineChange(request, "192.168.1.21");

                    if (result != null) {
                        JSONObject object = JSONObject.parseObject(result);
                        if (object.containsKey("code") && object.getInteger("code") != 200) {
                            String msg = object.getString("msg");
                            UpdateWrapper<TaskExecutionPlanEntity> updateWrapper = new UpdateWrapper<>();
                            updateWrapper.eq("id", plan.getTaskExecutionPlanId())
                                    .set("status", TaskExecutionStatuEnum.TASK_EXCEPTION.getCode())
                                    .set("non_exec_reason", msg);
                            taskExecutionPlanMapper.update(null, updateWrapper);
                        }
                    }
                } else {
                    UpdateWrapper<TaskExecutionPlanEntity> updateWrapper = new UpdateWrapper<>();
                    updateWrapper.eq("id", plan.getTaskExecutionPlanId())
                            .set("status", TaskExecutionStatuEnum.TASK_EXCEPTION.getCode())
                            .set("non_exec_reason", "审批超时，无法新增自动航线任务");
                    taskExecutionPlanMapper.update(null, updateWrapper);
                }

            }

        }else if (form.getApproveStatus() == FlightServiceApproveStatuEnum.NOT_APPROVED.getCode()) {
            int rows = updateStatusByFlightServiceTaskId(form.getId(), TaskExecutionStatuEnum.CANCELED.getCode(), "未审批通过，已取消");
            log.info("成功更新 {} 条任务执行计划状态", rows);
            if (rows <= 0) {
                return "更新任务执行计划状态失败";
            }
        }
        return null;
    }

    private int updateStatusByFlightServiceTaskId(Integer id, int code, String non_exec_reason) {
        UpdateWrapper<TaskExecutionPlanEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("flight_service_task_id", id)
                .eq("status", TaskExecutionStatuEnum.PENDING_APPROVAL.getCode())
                .set("status", code)
                .set("non_exec_reason", non_exec_reason);
        int update = taskExecutionPlanMapper.update(null, updateWrapper);
        log.info("成功更新 {} 条任务执行计划状态", update);
        return update;
    }

    /**
     * 分页查询飞行服务列表，包含下属任务执行计划
     * @param form 查询条件
     * @return 分页结果
     */
    @Override
    public IPage<FlightServiceTaskVO> queryFlightServiceTaskList(FlightServiceTaskQueryForm form) {

        Page<FlightServiceTaskVO> page = new Page<>(form.getPage(), form.getSize());
        IPage<FlightServiceTaskVO> flightServiceTaskVOIPage = flightServiceTaskMapper.selectFlightServiceTaskPage(page, form);
        List<FlightServiceTaskVO> flightServiceTaskVOS = flightServiceTaskVOIPage.getRecords();
        List<Integer> ids = flightServiceTaskVOS.stream()
                .map(FlightServiceTaskVO::getId)
                .collect(Collectors.toList());

        if (!ids.isEmpty()) {
            LambdaQueryWrapper<TaskExecutionPlanEntity> taskExecutionPlanQueryWrapper = new LambdaQueryWrapper<>();
            taskExecutionPlanQueryWrapper.in(TaskExecutionPlanEntity::getFlightServiceTaskId, ids);
            List<TaskExecutionPlanEntity> taskExecutionPlanEntities = taskExecutionPlanMapper.selectList(taskExecutionPlanQueryWrapper);
            Map<Integer, List<TaskExecutionPlanEntity>> map = taskExecutionPlanEntities.stream()
                    .collect(Collectors.groupingBy(TaskExecutionPlanEntity::getFlightServiceTaskId));

            // 遍历每个飞行服务任务
            for (FlightServiceTaskVO flightServiceTaskVO : flightServiceTaskVOS) {

                List<TaskExecutionPlanEntity> planEntities = map.getOrDefault(flightServiceTaskVO.getId(), Collections.emptyList());
                List<TaskExecutionPlanSimpleVO> taskExecutionPlanVOS = planEntities.stream().map(entity -> {
                    TaskExecutionPlanSimpleVO taskExecutionPlanVO = new TaskExecutionPlanSimpleVO(entity);
                    TaskExecutionStatuEnum statusEnum = TaskExecutionStatuEnum.fromCode(taskExecutionPlanVO.getStatus());
                    // 若状态未匹配到枚举，设置默认描述
                    taskExecutionPlanVO.setStatusDescription(statusEnum != null ? statusEnum.getDescription() : "未知状态");
                    LocalDateTime planExecTime = entity.getPlanExecTime();
                    Long estimateExecDuration = entity.getEstimateExecDuration();
                    // 预计结束时间
                    taskExecutionPlanVO.setEstimateEndTime(planExecTime.plusMinutes(estimateExecDuration));
                    taskExecutionPlanVO.setDroneSn(flightServiceTaskVO.getDroneSn());
                    return taskExecutionPlanVO;
                }).collect(Collectors.toList());
                flightServiceTaskVO.setTaskExecutionPlans(taskExecutionPlanVOS);

                // 计算状态
                calculateTaskStatus(flightServiceTaskVO);

                FlightServiceStatuEnum flightServiceStatuEnum = FlightServiceStatuEnum.fromCode(flightServiceTaskVO.getStatus());
                flightServiceTaskVO.setStatusDescription(flightServiceStatuEnum != null ? flightServiceStatuEnum.getDescription() : "未知状态");

            }
        }

        return flightServiceTaskVOIPage;
    }

    private static void calculateTaskStatus(FlightServiceTaskVO taskVO) {
        Integer approveStatus = taskVO.getApproveStatus();
        List<TaskExecutionPlanSimpleVO> executionPlans = taskVO.getTaskExecutionPlans();

        // 审批状态为待审批时，状态为待审批
        if (approveStatus == FlightServiceApproveStatuEnum.PENDING_APPROVAL.getCode()) {
            taskVO.setStatus(FlightServiceStatuEnum.PENDING_APPROVAL.getCode());
            return;
        }

        if (approveStatus == FlightServiceApproveStatuEnum.NOT_APPROVED.getCode()) {
            taskVO.setStatus(FlightServiceStatuEnum.NOT_APPROVED.getCode());
            return;
        }

        // 审批状态为已审批时，根据下属任务执行计划计算状态
        if (approveStatus == FlightServiceApproveStatuEnum.APPROVED.getCode()) {
            boolean hasException = false;
            boolean hasExecuting = false;
            boolean allPending = true;
            boolean allCompleted = true;

            // 检查所有任务执行计划
            if (executionPlans != null && !executionPlans.isEmpty()) {
                for (TaskExecutionPlanSimpleVO plan : executionPlans) {
                    Integer planStatus = plan.getStatus();

                    // 检查是否有任务异常
                    if (planStatus == TaskExecutionStatuEnum.TASK_EXCEPTION.getCode()) {
                        hasException = true;
                    }

                    // 检查是否有执行中
                    if (planStatus == TaskExecutionStatuEnum.EXECUTING.getCode()) {
                        hasExecuting = true;
                    }

                    // 检查是否全部待执行
                    if (planStatus != TaskExecutionStatuEnum.PENDING.getCode()) {
                        allPending = false;
                    }

                    // 检查是否全部已完成
                    if (planStatus != TaskExecutionStatuEnum.COMPLETED.getCode()) {
                        allCompleted = false;
                    }
                }
            }

            // 应用状态计算规则
            if (hasException) {
                taskVO.setStatus(FlightServiceStatuEnum.TASK_EXCEPTION.getCode());
            } else if (hasExecuting) {
                taskVO.setStatus(FlightServiceStatuEnum.FLYING.getCode());
            } else if (allCompleted) {
                taskVO.setStatus(FlightServiceStatuEnum.COMPLETED.getCode());
            } else if (allPending) {
                taskVO.setStatus(FlightServiceStatuEnum.PENDING.getCode());
            } else {
                // 处理其他混合状态（如部分已完成、部分待执行等）
                taskVO.setStatus(FlightServiceStatuEnum.EXECUTING.getCode());
            }
        }
    }

    private List<TaskExecutionPlanEntity> generateExecutionPlans(Integer flightServiceTaskId,List<LocalDateTime> allPlanExecTimePoints, FlightServicePublishForm form) {
        List<TaskExecutionPlanEntity> plans = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (LocalDateTime planExecTimePoint : allPlanExecTimePoints) {
            // 只添加当前时间之后的执行计划
            if (planExecTimePoint.isAfter(now)) {
                TaskExecutionPlanEntity plan = new TaskExecutionPlanEntity();
                plan.setFlightServiceTaskId(flightServiceTaskId);
                plan.setPlanExecTime(planExecTimePoint);
                plan.setEstimateExecDuration(form.getDroneRoundTripTime());
                plan.setStatus(0);
                plan.setCreateTime(LocalDateTime.now());
                plan.setUpdateTime(LocalDateTime.now());
                plans.add(plan);
            }
        }
        return plans;
    }

    private List<TaskAirlinePointEntity> convertToPointEntities(Integer taskId, FlightServicePublishForm form) {
        List<TaskAirlinePoint> formPoints = form.getPoints();
        List<TaskAirlinePointEntity> points = new ArrayList<>();
        for (TaskAirlinePoint formPoint : formPoints) {
            List<PointActionForm> actions = formPoint.getActions();
//            if (actions == null || actions.isEmpty()) {
//                continue;
//            }
            TaskAirlinePointEntity point = new TaskAirlinePointEntity();
            point.setFlightServiceTaskId(taskId);
            point.setAirlineId(form.getAirlineId());
            point.setSequence(formPoint.getSequence());
            point.setSpeed(formPoint.getSpeed() != null ? formPoint.getSpeed() : 8.0f);

            point.setActions(JSONObject.toJSONString(actions));
            points.add(point);
        }
        return points;
    }

    private FlightServiceTaskEntity convertToTaskEntity(FlightServicePublishForm form, Long userId) {
        FlightServiceTaskEntity entity = new FlightServiceTaskEntity();
        entity.setName(form.getName());
        entity.setTaskModule(form.getTaskModule());
        entity.setTempId(form.getTempId());
        entity.setAirlineId(form.getAirlineId());
        entity.setDroneId(form.getDroneId());
        if (!CollectionUtils.isEmpty(form.getWeekDays())) {
            entity.setWeekDays(JSONObject.toJSONString(form.getWeekDays()));
        }
        if (!CollectionUtils.isEmpty(form.getMonthDays())) {
            entity.setMonthDays(JSONObject.toJSONString(form.getMonthDays()));
        }
        entity.setTimePoints(JSONObject.toJSONString(form.getTimePoints()));
        entity.setExecutionPolicy(form.getExecutionPolicy());
        entity.setSupervisorId(form.getSupervisorId());
        entity.setApproveStatus(FlightServiceApproveStatuEnum.PENDING_APPROVAL.getCode());
        entity.setCreateTime(LocalDateTime.now());
        entity.setCreateBy(userId);
        entity.setUpdateTime(LocalDateTime.now());
        entity.setUpdateBy(userId);
        return entity;
    }

    private String validateExecutionTimes(AirlineTimeForm form) {

        List<String> timePoints = form.getTimePoints();

        // 校验时间点参数
        if (timePoints == null || timePoints.isEmpty()) {
            return "执行任务时间点不能为空";
        }

        Set<String> timeSet = new HashSet<>();
        for (String timePoint : timePoints) {
            if (timePoint == null || timePoint.trim().isEmpty()) {
                return "时间点不能为空字符串";
            }
            if (!timeSet.add(timePoint)) {
                return "时间点不能重复";
            }
        }

        if (form.getExecutionPolicy() == 2) {
            // 时间点必须在15分钟之后
            LocalDateTime now = LocalDateTime.now();

            for (String timePoint : timePoints) {
                try {
                    LocalDateTime parsedTime = LocalDateTime.parse(timePoint, YYYY_MM_DD_HH_MM);
                    if (!parsedTime.isAfter(now.plusMinutes(5))) {
                        return "执行时间必须在当前时间的5分钟之后";
                    }
                } catch (DateTimeParseException e) {
                    return "时间点格式错误，正确格式为yyyy-MM-dd HH:mm";
                }
            }
        }else{
            // 执行日期范围校验
            List<LocalDate> dateRange = form.getExecutionDateRange();
            if (CollectionUtils.isEmpty(dateRange)) {
                return "执行日期范围不能为空";
            }
            // 排序日期范围（确保按时间顺序处理）
            dateRange.sort(LocalDate::compareTo);

            LocalDate firstDate = dateRange.get(0);
            LocalDate lastDate = dateRange.get(dateRange.size() - 1);
            if (firstDate.isAfter(lastDate)) {
                return "执行日期范围起始日期不能晚于结束日期";
            }
            if (firstDate.isBefore(LocalDate.now())) {
                return "执行日期范围不能包含过去的日期";
            }

            for (String timePoint : timePoints) {
                try {
                    LocalTime.parse(timePoint, HH_MM);
                } catch (DateTimeParseException e) {
                    return "时间点格式错误，正确格式为HH:mm";
                }
            }

            if (form.getExecutionPolicy() == 3 || form.getExecutionPolicy() == 4) {
                List<Integer> weekDays = form.getWeekDays();
                if (CollectionUtils.isEmpty(weekDays)) {
                    return "执行任务周几不能为空";
                }
                for (Integer day : weekDays) {
                    if (day == null || day < 1 || day > 7) {
                        return "周几参数必须是1-7的整数";
                    }
                }
            }

            if (form.getExecutionPolicy() == 5) {
                List<Integer> monthDays = form.getMonthDays();
                if (CollectionUtils.isEmpty(monthDays)) {
                    return "执行任务每月日期不能为空";
                }

                for (Integer day : monthDays) {
                    if (day == null || day < 1 || day > 31) {
                        return "每月日期参数必须是1-31的整数";
                    }
                }
            }

        }

        // 验证任务时间间隔是否合理
        return checkTimeInterval(form);
    }

    // 验证任务时间间隔是否合理
    private String checkTimeInterval(AirlineTimeForm form) {
        // 计算飞行一个来回所需时间（秒），向上取整确保有足够时间
        long roundTripTime = (long) Math.ceil(form.getAirlineRoundTripDistance() / FLIGHT_SPEED_M_PER_S);
        long requiredSeconds = roundTripTime + TIME_CONFLICT_INTERVAL * 60;

        List<LocalDateTime> allPlanExecTimePoints = getAllPlanExecTimePoints(form);
        form.setAllPlanExecTimePoints(allPlanExecTimePoints);

        if (allPlanExecTimePoints.isEmpty()) {
            return "无法生成计划执行时间点";
        }

        // 时间点数量小于2时，无需验证间隔
        if (allPlanExecTimePoints.size() < 2) {
            return null;
        }

        // 按时间排序所有计划执行时间点
        Collections.sort(allPlanExecTimePoints);

        // 检查所有相邻时间点之间的间隔是否大于等于所需时间
        for (int i = 0; i < allPlanExecTimePoints.size() - 1; i++) {
            LocalDateTime current = allPlanExecTimePoints.get(i);
            LocalDateTime next = allPlanExecTimePoints.get(i + 1);
            long intervalSeconds = ChronoUnit.SECONDS.between(current, next);

            // 如果间隔小于所需时间，则不合理
            if (intervalSeconds < requiredSeconds) {
                return "时间点间隔小于所需时间 | 第一个时间点: " + current + ", 第二个时间点: " + next + ", 间隔: " + intervalSeconds / 60 + " 分钟" + " | 至少需要" + requiredSeconds / 60 + " 分钟";
            }
        }

        return null;
    }

    private String checkDroneTimeConflict(AirlineTimeForm form,List<LocalDateTime> allPlanExecTimePoints,List<TaskExecutionPlanEntity> existingPlans) {

        // 计算飞行一个来回所需时间（分钟），向上取整确保有足够时间
        long roundTripTime = (long) Math.ceil(form.getAirlineRoundTripDistance() / FLIGHT_SPEED_M_PER_S / 60);
        form.setDroneRoundTripTime(roundTripTime);

        if (existingPlans.isEmpty()) {
            return null;
        }

        // 检查时间冲突
        for (LocalDateTime executionTime : allPlanExecTimePoints) {
            // 计算执行计划结束时间
            LocalDateTime endTime = executionTime.plusMinutes(roundTripTime);
            for (TaskExecutionPlanEntity plan : existingPlans) {
                // 获取已存在的执行计划开始时间和结束时间
                LocalDateTime existingStartTime = plan.getPlanExecTime();
                LocalDateTime existingEndTime = existingStartTime.plusMinutes(plan.getEstimateExecDuration());

                if (isTimeConflict(executionTime, endTime, existingStartTime, existingEndTime)) {
                    return "该无人机在指定时间已有执行计划，存在时间冲突";
                }
            }
        }

        return null;
    }

    private List<LocalDateTime> getAllPlanExecTimePoints(AirlineTimeForm form) {
        // 构建任务的所有时间点
        List<LocalDateTime> allPlanExecTimePoints = new ArrayList<>();
        List<String> timePoints = form.getTimePoints();
        if (form.getExecutionPolicy() == 2) {
            for (String timePoint : timePoints) {
                LocalDateTime executionTime = LocalDateTime.parse(timePoint, YYYY_MM_DD_HH_MM);
                allPlanExecTimePoints.add(executionTime);
            }
        } else {
            List<LocalDate> dateRange = form.getExecutionDateRange();

            // 排序日期范围（确保按时间顺序处理）
            dateRange.sort(LocalDate::compareTo);
            LocalDate firstDate = dateRange.get(0);
            LocalDate lastDate = dateRange.get(dateRange.size() - 1);
            LocalDate currentDate = firstDate;

            if (form.getExecutionPolicy() == 3 || form.getExecutionPolicy() == 4) {
                // 循环遍历每一天
                while (!currentDate.isAfter(lastDate)) {
                    // 获取当前日期的星期几
                    DayOfWeek currentDayOfWeek = currentDate.getDayOfWeek();
                    int dayOfWeekValue = currentDayOfWeek.getValue(); // 1-7, 周一到周日
                    // 检查当前日期是否在weekDays列表中
                    List<Integer> weekDays = form.getWeekDays();
                    if (weekDays.contains(dayOfWeekValue)) {
                        // 为当前日期添加所有指定时间点的执行计划
                        for (String timePoint : timePoints) {
                            LocalTime time = LocalTime.parse(timePoint, HH_MM);
                            LocalDateTime executionTime = LocalDateTime.of(currentDate, time);
                            allPlanExecTimePoints.add(executionTime);
                        }
                    }
                    currentDate = currentDate.plusDays(1);
                }
            } else if (form.getExecutionPolicy() == 5) {

                // 处理月重复：每月的指定日期执行
                List<Integer> monthDays = form.getMonthDays(); // 假设表单中包含每月执行的日期（1-31）
                if (monthDays == null || monthDays.isEmpty()) {
                    return allPlanExecTimePoints; // 无指定日期则返回空
                }

                // 循环处理每个月，直到超过结束日期
                while (!currentDate.isAfter(lastDate)) {
                    int year = currentDate.getYear();
                    int month = currentDate.getMonthValue();

                    // 处理当月的每个指定日期
                    for (Integer day : monthDays) {
                        LocalDate execDate;
                        try {
                            // 尝试构建当月的指定日期（处理无效日期，如2月30日）
                            execDate = LocalDate.of(year, month, day);
                        } catch (DateTimeException e) {
                            // 日期无效（如2月30日），跳过当前日期
                            continue;
                        }

                        // 确保执行日期在[开始日期, 结束日期]范围内
                        if (execDate.isBefore(firstDate) || execDate.isAfter(lastDate)) {
                            continue;
                        }

                        // 为该日期添加所有指定时间点
                        for (String timePoint : timePoints) {
                            LocalTime time = LocalTime.parse(timePoint, HH_MM);
                            LocalDateTime executionTime = LocalDateTime.of(execDate, time);
                            allPlanExecTimePoints.add(executionTime);
                        }
                    }

                    // 移动到下个月的第一天
                    currentDate = currentDate.plusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
                }
            }
        }
        return allPlanExecTimePoints;
    }

    // 判断两个时间区间是否存在冲突（间隔小于30分钟）。
    private boolean isTimeConflict(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        // 第一个时间段结束到第二个时间段开始的时间差。
        Duration gap1 = Duration.between(end1, start2).abs();
        // 第二个时间段结束到第一个时间段开始的时间差。
        Duration gap2 = Duration.between(end2, start1).abs();
        // 如果任意一个时间间隔小于30分钟，则认为时间冲突，返回 true。
        return gap1.toMinutes() < TIME_CONFLICT_INTERVAL || gap2.toMinutes() < TIME_CONFLICT_INTERVAL;
    }

}