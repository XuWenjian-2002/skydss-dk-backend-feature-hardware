package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.manage.entity.Carrier;
import com.skydss.manage.query.CarrierQuery;
import com.skydss.manage.mapper.CarrierMapper;
import com.skydss.manage.service.ICarrierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 载具表
 *
 * @author yjh 
 * @since 2024-08-26
 */
@Service
public class CarrierServiceImpl extends ServiceImpl<CarrierMapper, Carrier> implements ICarrierService {

    @Autowired
    private CarrierMapper carrierMapper;

    @Override
    public IPage<Carrier> getCarriersPage(CarrierQuery query) {
        IPage<Carrier> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Carrier> queryWrapper = new LambdaQueryWrapper<>();
        IPage<Carrier> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public Carrier getInfoById(String id) {
        Carrier carrier = carrierMapper.selectById(id);
        return carrier;
    }

    @Override
    public int saveCarrier(Carrier carrier) {
        carrier.setIsEnable(1);
        int rows = carrierMapper.insert(carrier);
        return rows;
    }

    @Override
    public int updateCarrier(Carrier carrier) {
        UpdateWrapper<Carrier> updateWrapper = new UpdateWrapper<>();
        int rows = carrierMapper.updateById(carrier);
        return rows;
    }

}