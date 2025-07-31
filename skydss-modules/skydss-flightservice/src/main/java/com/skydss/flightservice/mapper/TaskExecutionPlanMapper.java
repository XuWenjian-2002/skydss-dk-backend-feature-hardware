package com.skydss.flightservice.mapper;

import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* 任务执行计划，发布时写入，记录任务的执行计划信息
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface TaskExecutionPlanMapper extends BaseMapper<TaskExecutionPlanEntity> {

    /**
     * 根据无人机ID查询所有任务执行计划
     * @param droneId 无人机ID
     * @return 任务执行计划列表
     */
    List<TaskExecutionPlanEntity> selectByDroneId(@Param("droneId") Integer droneId);
}