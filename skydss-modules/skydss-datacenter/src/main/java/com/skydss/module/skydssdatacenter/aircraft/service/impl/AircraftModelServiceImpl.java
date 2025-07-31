package com.skydss.module.skydssdatacenter.aircraft.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.skydss.common.core.utils.StringUtils;
import com.skydss.module.skydssdatacenter.aircraft.dto.SelectDTO;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.aircraft.entity.AircraftModel;
import com.skydss.module.skydssdatacenter.aircraft.entity.DeviceMaker;
import com.skydss.module.skydssdatacenter.aircraft.mapper.AircraftModelMapper;
import com.skydss.module.skydssdatacenter.aircraft.mapper.DeviceMakerMapper;
import com.skydss.module.skydssdatacenter.aircraft.query.AircraftModelQuery;
import com.skydss.module.skydssdatacenter.aircraft.service.IAircraftModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 航空器机型
 *
 * @author YLP
 * @since 2024-08-12
 */
@Service
public class AircraftModelServiceImpl extends ServiceImpl<AircraftModelMapper, AircraftModel> implements IAircraftModelService {

    @Autowired
    private AircraftModelMapper aircraftModelMapper;
    @Autowired
    private DeviceMakerMapper deviceMakerMapper;

    @Override
    public IPage<AircraftModel>   getAircraftModelsPage(AircraftModelQuery query) {
        IPage<AircraftModel> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<AircraftModel> mpjlambdaWrapper = new MPJLambdaWrapper<AircraftModel>()
                .selectAll(AircraftModel.class)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, AircraftModel::getDeviceMakerId)
                .selectAs(DeviceMaker::getName,AircraftModel::getDeviceMakerName);

        if (StringUtils.isNotNull(query.getCode())) {
            mpjlambdaWrapper.like(AircraftModel::getCode, query.getCode());
        }

        if (StringUtils.isNotNull(query.getName())) {
            mpjlambdaWrapper.like(AircraftModel::getName, query.getName());
        }

        if (StringUtils.isNotNull(query.getDeviceMakerName())) {
            mpjlambdaWrapper.like(AircraftModel::getDeviceMakerName, query.getDeviceMakerName());
        }

        if (StringUtils.isNotNull(query.getTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getTypeCode, query.getTypeCode());
        }

        if (StringUtils.isNotNull(query.getWingTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getWingTypeCode, query.getWingTypeCode());
        }

        if (StringUtils.isNotNull(query.getRunTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getRunTypeCode, query.getRunTypeCode());
        }

        if (StringUtils.isNotNull(query.getEnergyTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getEnergyTypeCode, query.getEnergyTypeCode());
        }
        IPage<AircraftModel> aircraftModelIPage = aircraftModelMapper.selectJoinPage(page, AircraftModel.class, mpjlambdaWrapper);
        return aircraftModelIPage;
    }

    @Override
    public List<AircraftModel> getAircraftModelsList(AircraftModelQuery query) {

        MPJLambdaWrapper<AircraftModel> mpjlambdaWrapper = new MPJLambdaWrapper<AircraftModel>()
                .selectAll(AircraftModel.class)
//                .selectAssociation(DeviceMaker.class, AircraftModel::getDeviceMaker)
//                .selectCollection(Aircraft.class, AircraftModel::getAircrafts)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, AircraftModel::getDeviceMakerId)
                .leftJoin(Aircraft.class, Aircraft::getModelId, AircraftModel::getId)
                .selectAs(DeviceMaker::getName,AircraftModel::getDeviceMakerName);

        if (StringUtils.isNotNull(query.getCode())) {
            mpjlambdaWrapper.like(AircraftModel::getCode, query.getCode());
        }

        if (StringUtils.isNotNull(query.getName())) {
            mpjlambdaWrapper.like(AircraftModel::getName, query.getName());
        }

        if (StringUtils.isNotNull(query.getDeviceMakerName())) {
            mpjlambdaWrapper.like(AircraftModel::getDeviceMakerName, query.getDeviceMakerName());
        }

        if (StringUtils.isNotNull(query.getTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getTypeCode, query.getTypeCode());
        }

        if (StringUtils.isNotNull(query.getWingTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getWingTypeCode, query.getWingTypeCode());
        }

        if (StringUtils.isNotNull(query.getRunTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getRunTypeCode, query.getRunTypeCode());
        }

        if (StringUtils.isNotNull(query.getEnergyTypeCode())) {
            mpjlambdaWrapper.like(AircraftModel::getEnergyTypeCode, query.getEnergyTypeCode());
        }

        List<AircraftModel> list = aircraftModelMapper.selectJoinList(AircraftModel.class, mpjlambdaWrapper);
        return list;
    }

    @Override
    public AircraftModel getInfoById(String id) {

        MPJLambdaWrapper mpjlambdaWrapper = new MPJLambdaWrapper<>()
                .selectAll(AircraftModel.class)
//                .selectAssociation(DeviceMaker.class, AircraftModel::getDeviceMaker)
                .leftJoin(DeviceMaker.class, DeviceMaker::getId, AircraftModel::getDeviceMakerId)
                .eq(AircraftModel::getId, id);
        AircraftModel aircraftModel = aircraftModelMapper.selectJoinOne(AircraftModel.class, mpjlambdaWrapper);

        return aircraftModel;
    }

    @Override
    public int saveAircraftModel(AircraftModel aircraftModel) {
        int rows = aircraftModelMapper.insert(aircraftModel);
        return rows;
    }

    @Override
    public int updateAircraftModel(AircraftModel aircraftModel) {
        UpdateWrapper<AircraftModel> updateWrapper = new UpdateWrapper<>();
        int rows = aircraftModelMapper.updateById(aircraftModel);
        return rows;
    }

    @Override
    public int importAircraftModel(List<AircraftModel> list, boolean updateSupport, String operName) {
        int successNum = 0;
        if (CollectionUtils.isNotEmpty(list) ){
            for (AircraftModel aircraftModel : list) {
                successNum= aircraftModelMapper.insert(aircraftModel);
                successNum++;
            }
        }
        System.out.println(successNum);
        return successNum;
    }

    @Override
    public List<SelectDTO> getSelectDTO() {
        List<AircraftModel> list = aircraftModelMapper.selectList(null);
        List<SelectDTO> list1  = new ArrayList<>();
        for (AircraftModel aircraft : list){

            SelectDTO selectDTO = new SelectDTO();
            selectDTO.setLabel(aircraft.getName());
            selectDTO.setValue(aircraft.getName());
            list1.add(selectDTO);

        }
        return list1;
    }
}