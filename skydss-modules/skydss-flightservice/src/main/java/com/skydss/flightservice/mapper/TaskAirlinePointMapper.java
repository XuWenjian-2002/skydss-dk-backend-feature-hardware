package com.skydss.flightservice.mapper;

import com.skydss.flightservice.domain.entity.TaskAirlinePointEntity;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 任务航点表，记录任务的航点信息
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface TaskAirlinePointMapper extends BaseMapper<TaskAirlinePointEntity> {
	
}