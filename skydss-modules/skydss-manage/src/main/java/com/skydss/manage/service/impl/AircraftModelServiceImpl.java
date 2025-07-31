package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.manage.entity.Aircraft;
import com.skydss.manage.entity.AircraftModel;
import com.skydss.manage.entity.DeviceMaker;
import com.skydss.manage.mapper.AircraftModelMapper;
import com.skydss.manage.mapper.DeviceMakerMapper;
import com.skydss.manage.query.AircraftModelQuery;
import com.skydss.manage.service.IAircraftModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 航空器机型
 *
 * @author yjh 
 * @since 2024-08-12
 */
@Service
public class AircraftModelServiceImpl extends ServiceImpl<AircraftModelMapper, AircraftModel> implements IAircraftModelService {

    @Autowired
    private AircraftModelMapper aircraftModelMapper;
    @Autowired
    private DeviceMakerMapper deviceMakerMapper;

    @Override
    public IPage<AircraftModel> getAircraftModelsPage(AircraftModelQuery query) {
        IPage<AircraftModel> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<AircraftModel> mpjlambdaWrapper = new MPJLambdaWrapper<AircraftModel>()
                .select(AircraftModel::getId);

        if (StringUtils.isNotBlank(query.getName())) {
            mpjlambdaWrapper.like(AircraftModel::getName, query.getName());
        }
        if (query.getIsEnable() != null) {
            mpjlambdaWrapper.eq(AircraftModel::getIsEnable, query.getIsEnable());
        }

        IPage<AircraftModel> aircraftModelIPage = aircraftModelMapper.selectJoinPage(page, AircraftModel.class, mpjlambdaWrapper);

        List<AircraftModel> records = aircraftModelIPage.getRecords();
        List<String> ids = records.stream().map(AircraftModel::getId).collect(Collectors.toList());
        MPJLambdaWrapper<AircraftModel>  mpjlambdaWrapperJoin = new MPJLambdaWrapper<AircraftModel>()
                .selectAll(AircraftModel.class)
                .selectAssociation(DeviceMaker.class, AircraftModel::getDeviceMaker)
                .selectCollection(Aircraft.class, AircraftModel::getAircrafts)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, AircraftModel::getDeviceMakerId)
                .leftJoin(Aircraft.class, Aircraft::getModelId, AircraftModel::getId);
        // 按创建时间升序排序
        mpjlambdaWrapperJoin.orderByDesc(AircraftModel::getCreateTime);
        // 按名称升序排序
        mpjlambdaWrapperJoin.orderByAsc(AircraftModel::getName);

        if (!ids.isEmpty()) {
            mpjlambdaWrapperJoin.in(true, AircraftModel::getId, ids);
            records = aircraftModelMapper.selectJoinList(AircraftModel.class, mpjlambdaWrapperJoin);
        }

        aircraftModelIPage.setRecords(records);
        return aircraftModelIPage;
    }

    @Override
    public AircraftModel getInfoById(String id) {

        MPJLambdaWrapper mpjlambdaWrapper = new MPJLambdaWrapper<>()
                .selectAll(AircraftModel.class)
                .selectAssociation(DeviceMaker.class, AircraftModel::getDeviceMaker)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, AircraftModel::getDeviceMakerId)
                .eq(AircraftModel::getId, id);
        AircraftModel aircraftModel = aircraftModelMapper.selectJoinOne(AircraftModel.class, mpjlambdaWrapper);

        return aircraftModel;
    }

    @Override
    public int saveAircraftModel(AircraftModel aircraftModel) {
        if (aircraftModel.getPayload() != null) {
            aircraftModel.setMaxTakeoffWeight(
                    aircraftModel.getEmptyWeight().add(aircraftModel.getPayload())
            );
        }else {
            aircraftModel.setMaxTakeoffWeight(aircraftModel.getEmptyWeight());
        }

        aircraftModel.setIsEnable(1);

        int rows = aircraftModelMapper.insert(aircraftModel);
        return rows;
    }

    @Override
    public int updateAircraftModel(AircraftModel aircraftModel) {
        if (aircraftModel.getPayload() != null) {
            aircraftModel.setMaxTakeoffWeight(
                    aircraftModel.getEmptyWeight().add(aircraftModel.getPayload())
            );
        }else {
            aircraftModel.setMaxTakeoffWeight(aircraftModel.getEmptyWeight());
        }
        int rows = aircraftModelMapper.updateById(aircraftModel);
        return rows;
    }

    @Override
    public String getIdByDeviceModelKey(String deviceModelKey) {
        MPJLambdaWrapper<AircraftModel> wrapper = new MPJLambdaWrapper<AircraftModel>()
                .select(AircraftModel::getId)
                .eq(AircraftModel::getDeviceModelKey, deviceModelKey);

        AircraftModel aircraftModel = aircraftModelMapper.selectJoinOne(AircraftModel.class, wrapper);
        return aircraftModel != null ? aircraftModel.getId() : null;
    }

}