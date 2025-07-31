package com.skydss.module.skydssdatacenter.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.skydss.common.core.utils.DateUtils;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {

        log.info("开始插入填充...");
        this.strictInsertFill(metaObject, "createTime", Date.class, DateUtils.getNowDate());
        this.strictInsertFill(metaObject, "updateTime", Date.class, DateUtils.getNowDate());
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        this.strictInsertFill(metaObject, "createBy", Long.class, sysUser.getUserId());
        this.strictInsertFill(metaObject, "updateBy", Long.class, sysUser.getUserId());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        log.info("开始更新填充...");
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        this.strictUpdateFill(metaObject, "updateTime", Date.class, DateUtils.getNowDate());
        this.strictUpdateFill(metaObject, "updateBy", Long.class, sysUser.getUserId());
    }
}