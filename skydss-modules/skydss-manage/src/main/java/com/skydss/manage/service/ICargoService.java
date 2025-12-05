package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.CargoQuery;
import com.skydss.manage.entity.Cargo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 货物
 *
 * @author yjh 
 * @since 2024-08-09
 */
public interface ICargoService extends IService<Cargo> {

    IPage<Cargo> getCargosPage(CargoQuery query);

    Cargo getInfoById(String id);

    int saveCargo(Cargo cargo);

    int updateCargo(Cargo cargo);
}