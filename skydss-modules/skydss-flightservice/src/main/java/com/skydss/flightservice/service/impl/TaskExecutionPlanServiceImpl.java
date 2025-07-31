package com.skydss.flightservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import com.skydss.flightservice.mapper.TaskExecutionPlanMapper;
import com.skydss.flightservice.service.ITaskExecutionPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 任务执行计划，发布时写入，记录任务的执行计划信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
@Service
public class TaskExecutionPlanServiceImpl extends ServiceImpl<TaskExecutionPlanMapper, TaskExecutionPlanEntity> implements ITaskExecutionPlanService {

    @Autowired
    private TaskExecutionPlanMapper taskExecutionPlanMapper;

}