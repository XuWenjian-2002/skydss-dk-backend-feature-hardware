package com.skydss.module.skydssdatacenter.aircraft.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.DeviceMaker;
import com.skydss.module.skydssdatacenter.aircraft.mapper.DeviceMakerMapper;
import com.skydss.module.skydssdatacenter.aircraft.query.DeviceMakerQuery;
import com.skydss.module.skydssdatacenter.aircraft.service.IDeviceMakerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
        queryWrapper.like(query.getName() != null, DeviceMaker::getName, query.getName())
                .like(query.getTypeCode() != null, DeviceMaker::getTypeCode, query.getTypeCode())
                .like(query.getCountry() != null, DeviceMaker::getCountry, query.getCountry())
                .like(query.getProvince() != null, DeviceMaker::getProvince, query.getProvince())
                .like(query.getCity() != null, DeviceMaker::getCity, query.getCity())
                .like(query.getContactPerson() != null, DeviceMaker::getContactPerson, query.getContactPerson())
                .like(query.getPhone() != null, DeviceMaker::getPhone, query.getPhone());

        IPage<DeviceMaker> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public List<DeviceMaker> getDeviceMakersList(DeviceMakerQuery query) {

        LambdaQueryWrapper<DeviceMaker> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(query.getName() != null, DeviceMaker::getName, query.getName())
                .like(query.getTypeCode() != null, DeviceMaker::getTypeCode, query.getTypeCode())
                .like(query.getCountry() != null, DeviceMaker::getCountry, query.getCountry())
                .like(query.getProvince() != null, DeviceMaker::getProvince, query.getProvince())
                .like(query.getCity() != null, DeviceMaker::getCity, query.getCity())
                .like(query.getContactPerson() != null, DeviceMaker::getContactPerson, query.getContactPerson())
                .like(query.getPhone() != null, DeviceMaker::getPhone, query.getPhone());

        List<DeviceMaker> list = deviceMakerMapper.selectList(queryWrapper);
        return list;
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

    @Override
    public String importDeviceMaker(List<DeviceMaker> list, boolean updateSupport, String operName) {
        int successNum = 0;
        if (CollectionUtils.isNotEmpty(list)) {
            for (DeviceMaker deviceMaker : list) {
                successNum= deviceMakerMapper.insert(deviceMaker);
                successNum++;
            }
        }
        System.out.println(successNum);
        return "successNum";
    }
}