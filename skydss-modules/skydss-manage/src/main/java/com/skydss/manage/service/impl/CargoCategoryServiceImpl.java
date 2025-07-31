package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.manage.entity.CargoCategory;
import com.skydss.manage.query.CargoCategoryQuery;
import com.skydss.manage.mapper.CargoCategoryMapper;
import com.skydss.manage.service.ICargoCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 货物分类
 *
 * @author yjh 
 * @since 2024-08-09
 */
@Service
public class CargoCategoryServiceImpl extends ServiceImpl<CargoCategoryMapper, CargoCategory> implements ICargoCategoryService {

    @Autowired
    private CargoCategoryMapper cargoCategoryMapper;

    @Override
    public IPage<CargoCategory> getCargoCategorysPage(CargoCategoryQuery query) {
        IPage<CargoCategory> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<CargoCategory> queryWrapper = new LambdaQueryWrapper<>();
        IPage<CargoCategory> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public CargoCategory getInfoById(String id) {
        CargoCategory cargoCategory = cargoCategoryMapper.selectById(id);
        return cargoCategory;
    }

    @Override
    public int saveCargoCategory(CargoCategory cargoCategory) {
        int rows = cargoCategoryMapper.insert(cargoCategory);
        return rows;
    }

    @Override
    public int updateCargoCategory(CargoCategory cargoCategory) {
        UpdateWrapper<CargoCategory> updateWrapper = new UpdateWrapper<>();
        int rows = cargoCategoryMapper.updateById(cargoCategory);
        return rows;
    }

}