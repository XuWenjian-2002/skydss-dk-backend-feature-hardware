package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.CargoCategoryQuery;
import com.skydss.manage.entity.CargoCategory;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 货物分类
 *
 * @author yjh 
 * @since 2024-08-09
 */
public interface ICargoCategoryService extends IService<CargoCategory> {

    IPage<CargoCategory> getCargoCategorysPage(CargoCategoryQuery query);

    CargoCategory getInfoById(String id);

    int saveCargoCategory(CargoCategory cargoCategory);

    int updateCargoCategory(CargoCategory cargoCategory);
}