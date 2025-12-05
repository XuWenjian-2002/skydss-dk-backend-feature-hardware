package com.skydss.aviation.mapper;

import com.skydss.aviation.domain.entity.AirlineEntity;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 航线表
*
* @author yjh 
* @since 2025-06-24
*/
@Mapper
public interface AirlineMapper extends BaseMapper<AirlineEntity> {
	
}