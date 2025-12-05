package com.skydss.flightservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.flightservice.domain.enums.TimeRangeEnum;
import com.skydss.flightservice.domain.form.InspectionTasksQueryForm;
import com.skydss.flightservice.domain.form.TaskExecutionPlanQueryForm;
import com.skydss.flightservice.domain.dto.TaskExecutionPlanData;
import com.skydss.flightservice.domain.form.TaskExecutionPlanStatusForm;
import com.skydss.flightservice.domain.vo.ExecutingTaskDetailVO;
import com.skydss.flightservice.domain.vo.TaskExecutionDetailVO;
import com.skydss.flightservice.domain.vo.TaskExecutionPlanVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 任务执行计划，发布时写入，记录任务的执行计划信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
public interface ITaskExecutionPlanService extends IService<TaskExecutionPlanEntity> {

    List<TaskExecutionPlanVO> selectTaskExecutionPlans(TaskExecutionPlanQueryForm form);

    IPage<TaskExecutionPlanVO> selectTaskExecutionPlansPage(TaskExecutionPlanQueryForm form);

    List<TaskExecutionPlanData> selectTaskExecutionPlanData(LocalDate date, Integer flightServiceTaskId);

    TaskExecutionDetailVO getTaskExecutionDetails(Integer taskId);

    String updateTaskExecutionPlanStatus(TaskExecutionPlanStatusForm form);

    IPage<TaskExecutionPlanVO> selectInspectionTasksPage(InspectionTasksQueryForm form);

    List<TaskExecutionPlanVO> selectTaskExecutionPlansByTimeRange(TimeRangeEnum rangeType);

    TaskExecutionPlanVO selectTaskExecutionPlanByDeviceSn(String deviceSn);

    /**
     * 检查并处理超时未执行的任务
     */
    void checkAndHandleTimeoutTasks();

    /**
     * 根据无人机SN码查询执行中任务详情（status为2，包含dss_flight_service_task任务信息、关联的图片和视频信息）
     * @param droneSn 无人机SN码（dss_drone表中的SN号）
     * @return 执行任务详情
     */
    ExecutingTaskDetailVO selectExecutingTaskDetailByDroneSn(String droneSn);

}