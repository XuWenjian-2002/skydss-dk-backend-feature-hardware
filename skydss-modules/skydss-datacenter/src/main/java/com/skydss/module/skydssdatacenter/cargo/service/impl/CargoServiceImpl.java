package com.skydss.module.skydssdatacenter.cargo.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.module.skydssdatacenter.aircraft.entity.DeviceMaker;
import com.skydss.module.skydssdatacenter.cargo.entity.CargoEntity;
import com.skydss.module.skydssdatacenter.cargo.mapper.CargoMapper;
import com.skydss.module.skydssdatacenter.cargo.query.CargoQuery;
import com.skydss.module.skydssdatacenter.cargo.service.CargoService;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 货物
 *
 * @author YLP
 * @since 1.0.0 2024-08-28
 */
@Service
@AllArgsConstructor
public class CargoServiceImpl extends ServiceImpl<CargoMapper, CargoEntity> implements CargoService {

    @Autowired
    private CargoMapper cargoMapper;

    @Override
    public IPage<CargoEntity> getCargosPage(CargoQuery query) {
        IPage<CargoEntity> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<CargoEntity > mpjlambdaWrapper = new MPJLambdaWrapper<CargoEntity >()
                .selectAll(CargoEntity.class)
                .like(query.getName()!=null, CargoEntity::getName, query.getName())
                .like(query.getCategoryCode()!=null, CargoEntity::getCategoryCode, query.getCategoryCode())
                .like(query.getDescription()!=null, CargoEntity::getDescription, query.getDescription())
                .eq(query.getWeight()!=null, CargoEntity::getWeight, query.getWeight())
                .eq(query.getVolume()!=null, CargoEntity::getVolume, query.getVolume())
                .eq(query.getValue()!=null, CargoEntity::getValue, query.getValue())
                .eq(query.getQuantity()!=null, CargoEntity::getQuantity, query.getQuantity());
        IPage<CargoEntity> page1 = this.page(page, mpjlambdaWrapper);
        return page1;
    }

    @Override
    public List<CargoEntity> getCargosList(CargoQuery query) {
        MPJLambdaWrapper<CargoEntity > mpjlambdaWrapper = new MPJLambdaWrapper<CargoEntity >()
                .selectAll(CargoEntity.class)
                .like(query.getName()!=null, CargoEntity::getName, query.getName())
                .like(query.getCategoryCode()!=null, CargoEntity::getCategoryCode, query.getCategoryCode())
                .like(query.getDescription()!=null, CargoEntity::getDescription, query.getDescription())
                .eq(query.getWeight()!=null, CargoEntity::getWeight, query.getWeight())
                .eq(query.getVolume()!=null, CargoEntity::getVolume, query.getVolume())
                .eq(query.getValue()!=null, CargoEntity::getValue, query.getValue())
                .eq(query.getQuantity()!=null, CargoEntity::getQuantity, query.getQuantity());
        List<CargoEntity> list = cargoMapper.selectList(mpjlambdaWrapper);
        return list;
    }

    @Override
    public CargoEntity getInfoById(String id) {
        CargoEntity entity = cargoMapper.selectById(id);
        return entity;
    }

    @Override
    public int saveCargo(CargoEntity cargo) {
        int rows = cargoMapper.insert(cargo);
        return rows;
    }

    @Override
    public int updateCargo(CargoEntity cargo) {
        UpdateWrapper<CargoEntity> updateWrapper = new UpdateWrapper<>();
        int rows = cargoMapper.updateById(cargo);
        return rows;
    }

    @Override
    public int importCargo(List<CargoEntity> list, boolean updateSupport, String operName) {
        int successNum = 0;
        if (CollectionUtils.isNotEmpty(list)) {
            for (CargoEntity entity : list) {
                successNum= cargoMapper.insert(entity);
                successNum++;
            }
        }
        System.out.println(successNum);
        return successNum;
    }
}