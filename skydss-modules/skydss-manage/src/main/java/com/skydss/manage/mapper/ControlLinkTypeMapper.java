package com.skydss.manage.mapper;

import com.skydss.manage.entity.ControlLinkType;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他
*
* @author yjh 
* @since 2024-08-26
*/
@Mapper
public interface ControlLinkTypeMapper extends BaseMapper<ControlLinkType> {
	
}