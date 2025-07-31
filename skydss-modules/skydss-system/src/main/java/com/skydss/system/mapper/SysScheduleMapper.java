package com.skydss.system.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.skydss.system.domain.SysSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
* 日程表
*
* @author YLP yanliping@skydss.com
* @since 2024-10-24
*/
@Mapper
public interface SysScheduleMapper extends MPJBaseMapper<SysSchedule> {

    @Select("SELECT * FROM \"sys_schedule\"\n" +
            "WHERE start_time::date = #{startDate}\n" +
            "AND create_by = #{createBy}\n" +
            "AND deleted = #{deleted}"
    )
    List<SysSchedule> getSysSchedulesList(@Param("startDate") Date startDate, @Param("createBy") Long createBy, @Param("deleted") int deleted);

}