package com.skydss.manage.mapper;

import com.skydss.manage.entity.CargoCategory;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 货物分类
*
* @author yjh 
* @since 2024-08-09
*/
@Mapper
public interface CargoCategoryMapper extends BaseMapper<CargoCategory> {
	
}