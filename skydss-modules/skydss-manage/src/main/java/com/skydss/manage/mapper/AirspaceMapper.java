package com.skydss.manage.mapper;

import com.skydss.manage.entity.Airspace;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 空域信息
*
* @author yjh 
* @since 2024-09-18
*/
@Mapper
public interface AirspaceMapper extends BaseMapper<Airspace> {
	
}