package com.skydss.system.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.skydss.system.domain.SysConvenientMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
* 便捷菜单权限表
*
* @author YLP yanliping@skydss.com
* @since 2024-10-30
*/
@Mapper
public interface SysConvenientMenuMapper extends MPJBaseMapper<SysConvenientMenu> {

    @Delete("DELETE FROM sys_convenient_menu\n" +
            "WHERE create_by = #{createBy}")
    void deleteByCreateBy(Long createBy);

	
}