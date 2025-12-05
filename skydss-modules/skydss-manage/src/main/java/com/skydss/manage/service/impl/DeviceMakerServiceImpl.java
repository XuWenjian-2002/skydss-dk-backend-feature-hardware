package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.manage.entity.DeviceMaker;
import com.skydss.manage.query.DeviceMakerQuery;
import com.skydss.manage.mapper.DeviceMakerMapper;
import com.skydss.manage.service.IDeviceMakerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 设备制造商
 *
 * @author yjh 
 * @since 2024-08-12
 */
@Service
public class DeviceMakerServiceImpl extends ServiceImpl<DeviceMakerMapper, DeviceMaker> implements IDeviceMakerService {

    @Autowired
    private DeviceMakerMapper deviceMakerMapper;

    @Override
    public IPage<DeviceMaker> getDeviceMakersPage(DeviceMakerQuery query) {
        IPage<DeviceMaker> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<DeviceMaker> queryWrapper = new LambdaQueryWrapper<>();
        IPage<DeviceMaker> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public DeviceMaker getInfoById(String id) {
        DeviceMaker deviceMaker = deviceMakerMapper.selectById(id);
        return deviceMaker;
    }

    @Override
    public int saveDeviceMaker(DeviceMaker deviceMaker) {
        int rows = deviceMakerMapper.insert(deviceMaker);
        return rows;
    }

    @Override
    public int updateDeviceMaker(DeviceMaker deviceMaker) {
        UpdateWrapper<DeviceMaker> updateWrapper = new UpdateWrapper<>();
        int rows = deviceMakerMapper.updateById(deviceMaker);
        return rows;
    }

}