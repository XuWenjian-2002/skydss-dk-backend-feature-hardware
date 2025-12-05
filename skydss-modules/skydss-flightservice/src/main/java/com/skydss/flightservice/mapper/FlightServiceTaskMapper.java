package com.skydss.flightservice.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skydss.flightservice.domain.entity.FlightServiceTaskEntity;
import com.skydss.flightservice.domain.form.FlightServiceTaskQueryForm;
import com.skydss.flightservice.domain.vo.FlightServiceTaskVO;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* 飞行服务任务主表
*
* @author yjh 
* @since 2025-07-04
*/
@Mapper
public interface FlightServiceTaskMapper extends BaseMapper<FlightServiceTaskEntity> {

    FlightServiceTaskVO selectFlightServiceTaskWithDetails(@Param("id") Integer id);

    // 分页查询飞行服务列表
    IPage<FlightServiceTaskVO> selectFlightServiceTaskPage(
            Page<FlightServiceTaskVO> page,
            @Param("form") FlightServiceTaskQueryForm form
    );
	
}