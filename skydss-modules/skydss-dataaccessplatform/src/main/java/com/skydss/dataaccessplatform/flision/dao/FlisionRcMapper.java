package com.skydss.dataaccessplatform.flision.dao;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skydss.dataaccessplatform.flision.entity.FlisionRc;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
* 1
*
* @author lym
* @since 2024-11-20
*/
@Mapper
public interface FlisionRcMapper extends BaseMapper<FlisionRc> {

    @Delete("delete from flision_Rc")
    void deleteAll();
}