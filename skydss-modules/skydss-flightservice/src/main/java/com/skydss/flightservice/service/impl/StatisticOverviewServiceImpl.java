package com.skydss.flightservice.service.impl;

import com.skydss.flightservice.domain.enums.TaskExecutionStatuEnum;
import com.skydss.flightservice.domain.enums.TimeRangeEnum;
import com.skydss.flightservice.domain.form.TaskExecutionPlanQueryForm;
import com.skydss.flightservice.domain.vo.StatisticOverviewVO;
import com.skydss.flightservice.domain.vo.TaskExecutionPlanVO;
import com.skydss.flightservice.service.IStatisticOverviewService;
import com.skydss.flightservice.service.ITaskExecutionPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StatisticOverviewServiceImpl implements IStatisticOverviewService {

    @Autowired
    ITaskExecutionPlanService taskExecutionPlanService;

    @Override
    public StatisticOverviewVO getStatisticOverviewByTimeRange(TimeRangeEnum rangeType) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDateTime = rangeType.calculateStartDateTime(now);
        TaskExecutionPlanQueryForm queryForm = new TaskExecutionPlanQueryForm();
        queryForm.setPlanExecTimeStart(startDateTime);
        queryForm.setPlanExecTimeEnd(now);
        queryForm.setStatus(TaskExecutionStatuEnum.COMPLETED.getCode());
        List<TaskExecutionPlanVO> taskExecutionPlanVOS = taskExecutionPlanService.selectTaskExecutionPlans(queryForm);

        long totalDuration = calculateTotalActualDuration(taskExecutionPlanVOS);
        int totalDistance = taskExecutionPlanVOS.stream()
                .map(TaskExecutionPlanVO::getAirlineDistance)
                .mapToInt(distance -> distance != null ? distance : 0)
                .sum();

        StatisticOverviewVO statisticOverviewVO = new StatisticOverviewVO();
        statisticOverviewVO.setInspectionTimes(taskExecutionPlanVOS.size());
        statisticOverviewVO.setTotalFlightSorties(taskExecutionPlanVOS.size());
        statisticOverviewVO.setTotalDuration(totalDuration);
        statisticOverviewVO.setTotalDistance(totalDistance);

        return statisticOverviewVO;
    }

    /**
     * 计算所有任务的实际执行总时长（分钟）
     * @param taskExecutionPlanVOS 任务执行计划列表
     * @return 总时长（分钟），如果没有有效数据则返回0
     */
    public long calculateTotalActualDuration(List<TaskExecutionPlanVO> taskExecutionPlanVOS) {
        long totalMinutes = 0;

        if (taskExecutionPlanVOS == null || taskExecutionPlanVOS.isEmpty()) {
            return totalMinutes;
        }

        for (TaskExecutionPlanVO plan : taskExecutionPlanVOS) {
            // 确保两个时间都不为null才进行计算
            if (plan.getActualExecTime() != null && plan.getActualEndTime() != null) {
                // 计算两个时间之间的间隔（分钟）
                Duration duration = Duration.between(plan.getActualExecTime(), plan.getActualEndTime());
                long minutes = duration.toMinutes();

                // 只累加正数时间（防止实际结束时间早于实际开始时间的情况）
                if (minutes > 0) {
                    totalMinutes += minutes;
                }
            }
        }

        return totalMinutes;
    }

}
