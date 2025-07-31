package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.ControlLinkTypeQuery;
import com.skydss.manage.entity.ControlLinkType;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他
 *
 * @author yjh 
 * @since 2024-08-26
 */
public interface IControlLinkTypeService extends IService<ControlLinkType> {

    IPage<ControlLinkType> getControlLinkTypesPage(ControlLinkTypeQuery query);

    ControlLinkType getInfoById(String id);

    int saveControlLinkType(ControlLinkType controlLinkType);

    int updateControlLinkType(ControlLinkType controlLinkType);
}