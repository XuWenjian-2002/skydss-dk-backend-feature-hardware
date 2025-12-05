package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.manage.entity.Cargo;
import com.skydss.manage.entity.CargoCategory;
import com.skydss.manage.query.CargoQuery;
import com.skydss.manage.mapper.CargoMapper;
import com.skydss.manage.service.ICargoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 货物
 *
 * @author yjh 
 * @since 2024-08-09
 */
@Service
public class CargoServiceImpl extends ServiceImpl<CargoMapper, Cargo> implements ICargoService {

    @Autowired
    private CargoMapper cargoMapper;

    @Override
    public IPage<Cargo> getCargosPage(CargoQuery query) {
        IPage<Cargo> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<Cargo> mpjBaseJoin = new MPJLambdaWrapper<Cargo>()
                .selectAll(Cargo.class)
                .selectAssociation(CargoCategory.class, Cargo::getCargoCategory)
                .leftJoin(CargoCategory.class, CargoCategory::getCode, Cargo::getCategoryCode);

        IPage<Cargo> aircraftIPage = cargoMapper.selectJoinPage(page, Cargo.class, mpjBaseJoin);

        return aircraftIPage;
    }

    @Override
    public Cargo getInfoById(String id) {

        MPJLambdaWrapper<Cargo> mpjBaseJoin = new MPJLambdaWrapper<Cargo>()
                .selectAll(Cargo.class)
                .selectAssociation(CargoCategory.class, Cargo::getCargoCategory)
                .leftJoin(CargoCategory.class, CargoCategory::getCode, Cargo::getCategoryCode)
                .eq(Cargo::getId, id);

        Cargo cargo = cargoMapper.selectJoinOne(Cargo.class, mpjBaseJoin);
        return cargo;
    }

    @Override
    public int saveCargo(Cargo cargo) {
        int rows = cargoMapper.insert(cargo);
        return rows;
    }

    @Override
    public int updateCargo(Cargo cargo) {
        UpdateWrapper<Cargo> updateWrapper = new UpdateWrapper<>();
        int rows = cargoMapper.updateById(cargo);
        return rows;
    }

}