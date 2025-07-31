package com.skydss.dataaccessplatform.flision.dao;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import com.skydss.dataaccessplatform.flision.entity.FlisionFlightTask;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
* 1
*
* @author lym
* @since 2024-11-20
*/
@Mapper
public interface FlisionFlightTaskMapper extends BaseMapper<FlisionFlightTask> {

    @Delete("delete from flision_flight_task")
    int deleteAll();
}