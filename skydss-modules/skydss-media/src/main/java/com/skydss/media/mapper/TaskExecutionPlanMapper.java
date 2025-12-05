package com.skydss.media.mapper;

import com.skydss.media.domain.vo.TaskExecutionPlanDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
* 任务执行计划，发布时写入，记录任务的执行计划信息
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface TaskExecutionPlanMapper{

    /**
     * 查询任务执行计划详情
     * @param id 任务执行计划ID
     * @return 任务执行计划详情
     */
    TaskExecutionPlanDTO selectTaskExecutionPlanById(@Param("id") Long id);

    /**
     * 根据无人机SN、实际开始时间和实际结束时间查询任务执行计划
     * @param boxSn 无人机SN码（dss_drone表中的SN号）
     * @param actualStartTime 实际开始时间
     * @param actualEndTime 实际结束时间（可为空，为空时只匹配实际开始时间）
     * @return 任务执行计划详情
     */
    TaskExecutionPlanDTO selectTaskByBoxSnAndTimeRange(
            @Param("boxSn") String boxSn,
            @Param("actualStartTime") java.time.LocalDateTime actualStartTime,
            @Param("actualEndTime") java.time.LocalDateTime actualEndTime
    );

}