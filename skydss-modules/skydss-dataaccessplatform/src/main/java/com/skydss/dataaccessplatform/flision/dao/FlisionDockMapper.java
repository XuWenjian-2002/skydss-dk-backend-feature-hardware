package com.skydss.dataaccessplatform.flision.dao;


import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* 1
*
* @author lym
* @since 2024-11-20
*/
@Mapper
public interface FlisionDockMapper extends BaseMapper<FlisionDock> {

    @Delete("delete from flision_dock")
    void deleteAll();
}