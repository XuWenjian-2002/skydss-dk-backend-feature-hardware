package com.skydss.module.skydssdatacenter.cargo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import com.skydss.module.skydssdatacenter.cargo.entity.CargoEntity;
import com.skydss.module.skydssdatacenter.cargo.query.CargoQuery;


import java.util.List;

/**
 * 货物
 *
 * @author YLP
 * @since 1.0.0 2024-08-28
 */
public interface CargoService extends IService<CargoEntity> {

    IPage<CargoEntity> getCargosPage(CargoQuery query);

    List<CargoEntity> getCargosList(CargoQuery query);

    CargoEntity getInfoById(String id);

    int saveCargo(CargoEntity Cargo);

    int updateCargo(CargoEntity Cargo);

    int importCargo(List<CargoEntity> CargoList,boolean updateSupport, String operName);
}