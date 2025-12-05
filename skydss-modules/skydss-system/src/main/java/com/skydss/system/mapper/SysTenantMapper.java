package com.skydss.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.skydss.system.domain.SysTenant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
* 租户表
*
* @author YLP yanliping@skydss.com
* @since 2025-02-25
*/
@Mapper
public interface SysTenantMapper extends BaseMapper<SysTenant> {


    @Select("SELECT * FROM sys_tenant WHERE deleted = 0\n" +
            "AND (tenant_name LIKE '%${searchValue}%'\n" +
            "OR tenant_contact_name LIKE '%${searchValue}%'\n" +
            "OR tenant_phone LIKE '%${searchValue}%'\n" +
            "OR tenant_state LIKE '%${searchValue}%'\n" +
            "OR TO_CHAR(tenant_start_time, 'YYYY-MM-DD') LIKE '%${searchValue}%'\n" +
            "OR TO_CHAR(tenant_end_time, 'YYYY-MM-DD') LIKE '%${searchValue}%'\n" +
            ")\n" +
            "ORDER BY update_time DESC")
    Page<SysTenant> getSysTenantBySearchValue(Page<SysTenant> page, @Param("searchValue") String searchValue);

}