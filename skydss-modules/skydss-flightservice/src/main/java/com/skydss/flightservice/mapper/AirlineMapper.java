package com.skydss.flightservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.flightservice.domain.entity.AirlineEntity;
import org.apache.ibatis.annotations.Mapper;

/**
* 航线表
*
* @author yjh 
* @since 2025-06-24
*/
@Mapper
public interface AirlineMapper extends BaseMapper<AirlineEntity> {
	
}