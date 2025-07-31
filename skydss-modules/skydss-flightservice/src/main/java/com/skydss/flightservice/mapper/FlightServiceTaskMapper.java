package com.skydss.flightservice.mapper;

import com.skydss.flightservice.domain.entity.FlightServiceTaskEntity;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 飞行服务任务主表
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface FlightServiceTaskMapper extends BaseMapper<FlightServiceTaskEntity> {
	
}