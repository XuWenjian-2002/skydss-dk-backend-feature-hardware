package com.skydss.module.skydssactiviti.flightmanage.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.skydss.system.api.domain.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.io.Serializable;

@Mapper
public interface SysUserMapper extends MPJBaseMapper<SysUser> {
    // 可以添加自定义的方法

    @Select("select  * from sys_user where user_id = #{id}")
    SysUser selectSysUserById(long id);
}
