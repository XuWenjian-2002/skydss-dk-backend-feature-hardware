package com.skydss.module.skydssdatacenter.cargo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.module.skydssdatacenter.cargo.entity.CargoCategoryEntity;
import com.skydss.module.skydssdatacenter.cargo.query.CargoCategoryQuery;


import java.util.List;

/**
 * 货物分类
 *
 * @author YLP
 * @since 1.0.0 2024-08-28
 */
public interface CargoCategoryService extends IService<CargoCategoryEntity> {

    IPage<CargoCategoryEntity> getCargoCategorysPage(CargoCategoryQuery query);

    List<CargoCategoryEntity> getCargoCategorysList(CargoCategoryQuery query);

    CargoCategoryEntity getInfoById(String id);

    int saveCargoCategory(CargoCategoryEntity cargoCategory);

    int updateCargoCategory(CargoCategoryEntity cargoCategory);

    int importCargoCategory(List<CargoCategoryEntity> cargoCategoryList,boolean updateSupport, String operName);
}