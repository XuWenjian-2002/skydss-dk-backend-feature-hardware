package com.skydss.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.system.domain.SysDeptNew;
import com.skydss.system.query.SysDeptNewQuery;


/**
 * 新部门表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-03-17
 */
public interface ISysDeptNewService extends IService<SysDeptNew> {

    IPage<SysDeptNew> getSysDeptNewsPage(SysDeptNewQuery query);

    SysDeptNew getInfoById(String id);

    int saveSysDeptNew(SysDeptNew sysDeptNew);

    int updateSysDeptNew(SysDeptNew sysDeptNew);
}