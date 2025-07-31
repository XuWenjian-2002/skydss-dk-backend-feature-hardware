package com.skydss.manage.mapper;


import com.github.yulichang.base.MPJBaseMapper;
import com.skydss.common.datasource.annotation.Slave;
import com.skydss.manage.entity.AircraftOperator;
import org.apache.ibatis.annotations.Mapper;

/**
* 无人机操控员登记信息
*
* @author YLP yanliping@skydss.com
* @since 2024-10-14
*/
@Mapper
@Slave
public interface AircraftOperatorMapper extends MPJBaseMapper<AircraftOperator> {



}