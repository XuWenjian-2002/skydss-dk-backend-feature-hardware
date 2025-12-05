package com.skydss.module.skydssactiviti.flightmanage.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseMapper;
//import com.skydss.common.datasource.annotation.Slave;
import com.skydss.module.skydssactiviti.flightmanage.entity.FlightPlanApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
* 飞行计划申请表
*
* @author YLP yanliping@skydss.com
* @since 2024-09-20
*/
@Mapper
//@Slave
public interface FlightPlanApplyMapper extends MPJBaseMapper<FlightPlanApply> {

    @Select("SELECT * FROM flight_plan_apply WHERE deleted=0\n" +
            "AND applicant = #{applicant}\n" +
            "AND (plan_req_no LIKE '%${searchValue}%' \n" +
            "OR TO_CHAR(create_time, 'YYYY-MM-DD HH24:MI:SS') LIKE '%${searchValue}%' \n" +
            "OR state LIKE '%${searchValue}%' \n" +
            "OR takeoff_confirmation LIKE '%${searchValue}%' \n" +
            "OR landing_report LIKE '%${searchValue}%' \n" +
            "OR mission_type_code LIKE '%${searchValue}%' \n" +
            "OR control_mode LIKE '%${searchValue}%' \n" +
            "OR flight_mode LIKE '%${searchValue}%' \n" +
            "OR is_emergency LIKE '%${searchValue}%' \n" +
            "OR TO_CHAR(start_time, 'YYYY-MM-DD HH24:MI:SS') LIKE '%${searchValue}%' )"+
            "ORDER BY update_time DESC"
    )
    Page<FlightPlanApply> getFlightPlanApplysPage(Page<FlightPlanApply> page, @Param("searchValue") String searchValue,@Param("applicant") String applicant);

    @Select("SELECT *\n" +
            "FROM flight_plan_apply\n" +
            "WHERE create_time >= NOW() - INTERVAL '${days}'" +
            "AND deleted = 0;")
    List<FlightPlanApply> getFlightPlanApplys(String days);

}