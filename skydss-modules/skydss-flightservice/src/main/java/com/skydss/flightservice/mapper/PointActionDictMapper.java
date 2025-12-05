package com.skydss.flightservice.mapper;

import com.skydss.flightservice.domain.entity.PointActionDictEntity;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 航点动作字典表，记录航点动作的编码及相关信息
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface PointActionDictMapper extends BaseMapper<PointActionDictEntity> {
	
}