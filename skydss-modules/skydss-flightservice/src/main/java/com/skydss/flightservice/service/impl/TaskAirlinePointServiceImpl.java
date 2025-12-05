package com.skydss.flightservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.flightservice.domain.entity.TaskAirlinePointEntity;
import com.skydss.flightservice.mapper.TaskAirlinePointMapper;
import com.skydss.flightservice.service.ITaskAirlinePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 任务航点表，记录任务的航点信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
@Service
public class TaskAirlinePointServiceImpl extends ServiceImpl<TaskAirlinePointMapper, TaskAirlinePointEntity> implements ITaskAirlinePointService {

    @Autowired
    private TaskAirlinePointMapper taskAirlinePointMapper;

}