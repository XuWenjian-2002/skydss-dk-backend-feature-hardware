package com.skydss.flightservice.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.flightservice.domain.entity.AirlineEntity;
import com.skydss.flightservice.domain.entity.TaskAirlinePointEntity;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import com.skydss.flightservice.domain.form.FlightServicePublishForm;
import com.skydss.flightservice.domain.form.PointAction;
import com.skydss.flightservice.domain.form.TaskAirlinePoint;
import com.skydss.flightservice.domain.vo.DroneVO;
import com.skydss.flightservice.domain.form.AirlineTimeForm;
import com.skydss.flightservice.domain.entity.FlightServiceTaskEntity;
import com.skydss.flightservice.mapper.AirlineMapper;
import com.skydss.flightservice.mapper.FlightServiceTaskMapper;
import com.skydss.flightservice.mapper.TaskAirlinePointMapper;
import com.skydss.flightservice.mapper.TaskExecutionPlanMapper;
import com.skydss.flightservice.service.IFlightServiceTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 飞行服务任务主表
 *
 * @author yjh 
 * @since 2025-07-04
 */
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

    private static final DateTimeFormatter SINGLE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final DateTimeFormatter TIME_POINT_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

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

        // 计算飞行一个来回的总距离（米）
        double airlineRoundTripDistance  = airline.getDistance() * 2;
        form.setAirlineRoundTripDistance(airlineRoundTripDistance);

        Integer frequencyType = form.getFrequencyType();
        if (frequencyType == 1) {
            // 验证单次执行时间
            return validateSingleExecutionTime(form);
        } else if (frequencyType == 2) {
            // 验证多频执行计划
            return validateMultiFrequencyTimes(form);
        } else {
            return "频率类型错误";
        }
    }

    @Override
    public List<DroneVO> queryAvailableDrones(AirlineTimeForm form) {
        return List.of();
    }

    @Override
    public String publishFlightService(FlightServicePublishForm form, Long userId) {

        String validateAirlineTime = validateAirlineTime(form);
        if (!validateAirlineTime.isEmpty()) {
            return validateAirlineTime;
        }

        // 检查无人机时间冲突
        String timeConflictResult = checkDroneTimeConflict(form);
        if (!timeConflictResult.isEmpty()) {
            return timeConflictResult;
        }

        // 保存主表信息
        FlightServiceTaskEntity flightServiceTaskEntity = convertToTaskEntity(form, userId);
        flightServiceTaskMapper.insert(flightServiceTaskEntity);
        Integer taskId = flightServiceTaskEntity.getId();

        // 生成执行计划
        List<TaskExecutionPlanEntity> plans = generateExecutionPlans(taskId, form);
        for (TaskExecutionPlanEntity plan : plans) {
            taskExecutionPlanMapper.insert(plan);
        }

        // 保存航点信息
        List<TaskAirlinePointEntity> taskAirlinePointEntities = convertToPointEntities(taskId, form);
        for (TaskAirlinePointEntity taskAirlinePointEntity : taskAirlinePointEntities) {
            taskAirlinePointMapper.insert(taskAirlinePointEntity);
        }

        return "";
    }

    private List<TaskExecutionPlanEntity> generateExecutionPlans(Integer taskId, FlightServicePublishForm form) {
        List<TaskExecutionPlanEntity> plans = new ArrayList<>();

        if (form.getFrequencyType() == 1) {
            // 单次执行计划
            String singleExecutionTime = form.getSingleExecuteTime();
            TaskExecutionPlanEntity plan = new TaskExecutionPlanEntity();
            plan.setTaskId(taskId);
            LocalDateTime time = LocalDateTime.parse(singleExecutionTime, SINGLE_TIME_FORMAT);
            plan.setPlanExecTime(time);
            plan.setStatus(0); // 未执行
            plan.setCreateTime(LocalDateTime.now());
            plans.add(plan);
        } else if (form.getFrequencyType() == 2) {
            // 多频执行计划 - 需要根据weekDays和timePoints生成多个执行计划
            LocalDateTime now = LocalDateTime.now();
            List<LocalDateTime> multiFrequencyAllTimePoints = form.getMultiFrequencyAllTimePoints();
            for (LocalDateTime executionTime : multiFrequencyAllTimePoints) {
                // 只添加当前时间之后的执行计划
                if (executionTime.isAfter(now)) {
                    TaskExecutionPlanEntity plan = new TaskExecutionPlanEntity();
                    plan.setTaskId(taskId);
                    plan.setPlanExecTime(executionTime);
                    plan.setEstimateExecDuration(form.getDroneRoundTripTime());
                    plan.setStatus(0);
                    plan.setCreateTime(LocalDateTime.now());
                    plans.add(plan);
                }
            }
        }

        return plans;
    }

    private List<TaskAirlinePointEntity> convertToPointEntities(Integer taskId, FlightServicePublishForm form) {
        List<TaskAirlinePoint> formPoints = form.getPoints();
        List<TaskAirlinePointEntity> points = new ArrayList<>();
        for (TaskAirlinePoint formPoint : formPoints) {
            TaskAirlinePointEntity point = new TaskAirlinePointEntity();
            point.setTaskId(taskId);
            point.setAirlineId(form.getAirlineId());
            point.setSequence(formPoint.getSequence());
            point.setSpeed(formPoint.getSpeed() != null ? formPoint.getSpeed() : 8.0f);
            List<PointAction> actions = formPoint.getActions();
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
        entity.setFrequencyType(form.getFrequencyType());
        List<Integer> weekDays = form.getWeekDays();
        List<String> timePoints = form.getTimePoints();
        entity.setWeekDays(JSONObject.toJSONString(weekDays));
        entity.setTimePoints(JSONObject.toJSONString(timePoints));
        entity.setSupervisorId(form.getSupervisorId());
        entity.setApproveStatus(1);
        entity.setCreateTime(LocalDateTime.now());
        entity.setCreateBy(userId);
        return entity;
    }

    private String validateMultiFrequencyTimes(AirlineTimeForm form) {
        List<Integer> weekDays = form.getWeekDays();
        List<String> timePoints = form.getTimePoints();

        // 校验周几参数
        if (weekDays == null || weekDays.isEmpty()) {
            return "多频任务的周几不能为空";
        }
        for (Integer day : weekDays) {
            if (day == null || day < 1 || day > 7) {
                return "周几参数必须是1-7的整数";
            }
        }

        // 校验时间点参数
        if (timePoints == null || timePoints.isEmpty()) {
            return "多频任务的每日时间点不能为空";
        }
        Set<String> timeSet = new HashSet<>();
        for (String timePoint : timePoints) {
            if (timePoint == null || timePoint.trim().isEmpty()) {
                return "时间点不能为空字符串";
            }
            try {
                LocalTime.parse(timePoint, TIME_POINT_FORMAT);
            } catch (DateTimeParseException e) {
                return "时间点格式错误，正确格式为HH:mm:ss";
            }
            if (!timeSet.add(timePoint)) {
                return "时间点不能重复";
            }
        }

        // 校验时间冲突
        return checkTimeInterval(form);
    }

    private String validateSingleExecutionTime(AirlineTimeForm form) {
        String singleTime = form.getSingleExecuteTime();
        if (singleTime == null || singleTime.trim().isEmpty()) {
            return "单次执行时间不能为空";
        }
        try {
            LocalDateTime.parse(singleTime, SINGLE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            return "单次执行时间格式错误，正确格式为yyyy-MM-dd HH:mm";
        }
        return "";
    }

    // 验证多频任务时间间隔是否合理
    private String checkTimeInterval(AirlineTimeForm form) {

        // 计算飞行一个来回所需时间（秒），向上取整确保有足够时间
        long roundTripTime = (long) Math.ceil(form.getAirlineRoundTripDistance() / FLIGHT_SPEED_M_PER_S);

        // 将时间点字符串转换为LocalTime并排序
        List<LocalTime> timePoints = convertToLocalTimes(form.getTimePoints());
        if (timePoints.size() < 2) {
            return ""; // 只有一个时间点，无需验证间隔
        }

        // 检查所有相邻时间点之间的间隔是否大于等于飞行时间
        long requiredSeconds = roundTripTime + TIME_CONFLICT_INTERVAL * 60;
        // 检查相邻时间点之间的间隔
        for (int i = 0; i < timePoints.size() - 1; i++) {
            LocalTime current = timePoints.get(i);
            LocalTime next = timePoints.get(i + 1);
            long intervalSeconds = ChronoUnit.SECONDS.between(current, next);

            // 如果间隔小于所需时间，则不合理
            if (intervalSeconds < requiredSeconds) {
                return "时间点间隔小于所需时间 | 第一个时间点: " + current + ", 第二个时间点: " + next + ", 间隔: " + intervalSeconds / 60 + " 分钟" + " | 至少需要" + requiredSeconds / 60 + " 分钟";
            }
        }

        // 当周几是连续的时候检查最后一个时间点和第一个时间点之间的间隔（考虑跨天情况）
        if (areDaysConsecutive(form.getWeekDays())) {
            LocalTime first = timePoints.get(0);
            LocalTime last = timePoints.get(timePoints.size() - 1);
            long overnightInterval = 24 * 60 * 60 - ChronoUnit.SECONDS.between(first, last);

            if (overnightInterval < requiredSeconds) {
                return "时间点间隔小于所需时间 | 第一个时间点: " + last + ", 第二个时间点: " + first + ", 间隔: " + overnightInterval / 60 + " 分钟" + " | 至少需要" + requiredSeconds / 60 + " 分钟";
            }
        }

        return "";
    }

    // 将时间点字符串列表转换为LocalTime列表并排序
    private List<LocalTime> convertToLocalTimes(List<String> timePoints) {
        List<LocalTime> localTimes = new ArrayList<>();
        for (String timePoint : timePoints) {
            try {
                localTimes.add(LocalTime.parse(timePoint));
            } catch (Exception e) {
                // 处理无效时间格式
                throw new IllegalArgumentException("Invalid time format: " + timePoint, e);
            }
        }
        // 按时间排序
        Collections.sort(localTimes);
        return localTimes;
    }

    // 判断给定的星期几是否是连续的
    private boolean areDaysConsecutive(List<Integer> days) {
        if (days == null || days.size() <= 1) return true;

        Collections.sort(days); // 排序

        for (int i = 1; i < days.size(); i++) {
            int prev = days.get(i - 1);
            int curr = days.get(i);
            if (curr != prev + 1 && !(prev == 7 && curr == 1)) { // 允许从周日（7）到周一（1）
                return false;
            }
        }
        return true;
    }

    private String checkDroneTimeConflict(FlightServicePublishForm form) {
        // 查询该无人机的已存在的执行计划
        Integer droneId = form.getDroneId();
        List<TaskExecutionPlanEntity> existingPlans = taskExecutionPlanMapper.selectByDroneId(droneId);

        // 计算飞行一个来回所需时间（分钟），向上取整确保有足够时间
        long roundTripTime = (long) Math.ceil(form.getAirlineRoundTripDistance() / FLIGHT_SPEED_M_PER_S / 60);
        form.setDroneRoundTripTime(roundTripTime);

        if (form.getFrequencyType() == 1) {
            // 单次执行计划
            LocalDateTime singleExecutionTime = LocalDateTime.parse(form.getSingleExecuteTime(), SINGLE_TIME_FORMAT);
            // 计算单次执行计划结束时间
            LocalDateTime endTime = singleExecutionTime.plusMinutes(roundTripTime);
            // 检查时间冲突
            for (TaskExecutionPlanEntity plan : existingPlans) {
                // 获取已存在的执行计划开始时间和结束时间
                LocalDateTime existingStartTime = plan.getPlanExecTime();
                LocalDateTime existingEndTime = existingStartTime.plusMinutes(plan.getEstimateExecDuration());

                if (isTimeConflict(singleExecutionTime, endTime, existingStartTime, existingEndTime)) {
                    return "该无人机在指定时间已有执行计划，存在时间冲突";
                }
            }
        } else if (form.getFrequencyType() == 2) {
            // 多频执行计划
            List<LocalDateTime> localDateTimes = getMultiFrequencyAllTimePoints(form);
            // 检查时间冲突
            for (LocalDateTime executionTime : localDateTimes) {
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
        }

        return "";
    }

    private List<LocalDateTime> getMultiFrequencyAllTimePoints(FlightServicePublishForm form) {
        // 构建多频任务的所有时间点
        List<LocalDateTime> allTimePoints = new ArrayList<>();
        List<Integer> weekDays = form.getWeekDays();
        List<String> timePoints = form.getTimePoints();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneMonthLater = now.plusMonths(1);

        // 遍历未来一个月的每一天
        LocalDate currentDate = now.toLocalDate();
        LocalDate endDate = oneMonthLater.toLocalDate();

        // 循环遍历每一天
        while (!currentDate.isAfter(endDate)) {
            // 获取当前日期的星期几
            DayOfWeek currentDayOfWeek = currentDate.getDayOfWeek();
            int dayOfWeekValue = currentDayOfWeek.getValue(); // 1-7, 周一到周日
            // 检查当前日期是否在weekDays列表中
            if (weekDays.contains(dayOfWeekValue)) {
                // 为当前日期添加所有指定时间点的执行计划
                for (String timePoint : timePoints) {
                    LocalTime time = LocalTime.parse(timePoint, TIME_POINT_FORMAT);
                    LocalDateTime executionTime = LocalDateTime.of(currentDate, time);
                    allTimePoints.add(executionTime);
                }
            }
            currentDate = currentDate.plusDays(1);
        }
        form.setMultiFrequencyAllTimePoints(allTimePoints);
        return allTimePoints;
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