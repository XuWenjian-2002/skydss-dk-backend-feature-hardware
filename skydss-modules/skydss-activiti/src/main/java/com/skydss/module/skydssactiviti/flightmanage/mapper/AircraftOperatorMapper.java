package com.skydss.module.skydssactiviti.flightmanage.mapper;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseMapper;
//import com.skydss.common.datasource.annotation.Slave;
import com.skydss.module.skydssactiviti.flightmanage.entity.AircraftOperator;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
* 无人机操控员登记信息
*
* @author YLP yanliping@skydss.com
* @since 2024-10-14
*/
@Mapper
//@Slave
public interface AircraftOperatorMapper extends MPJBaseMapper<AircraftOperator> {

    @Select("SELECT * FROM aircraft_operator WHERE deleted=0 \n" +
            "AND (TO_CHAR(issue_date, 'YYYY-MM-DD') LIKE '%${searchValue}%' \n" +
            "OR TO_CHAR(expiration_date, 'YYYY-MM-DD') LIKE '%${searchValue}%' \n"+
            "OR license_no LIKE '%${searchValue}%' OR user_name LIKE '%${searchValue}%' \n" +
            "OR license_type_code LIKE '%${searchValue}%' \n" +
            "OR category_level LIKE '%${searchValue}%' \n" +
            "OR grade_level LIKE '%${searchValue}%' \n" +
            "OR beyond_visual_range_level LIKE '%${searchValue}%' \n" +
            "OR type LIKE '%${searchValue}%' \n" +
            "OR instructor_level LIKE '%${searchValue}%')"+
            "ORDER BY update_time DESC"
    )
    Page<AircraftOperator> getAircraftOperatorBySearchValue(Page<AircraftOperator> page, @Param("searchValue") String searchValue);

}