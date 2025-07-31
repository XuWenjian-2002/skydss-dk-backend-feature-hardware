package com.skydss.module.skydssdatacenter.cargo.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.module.skydssdatacenter.cargo.entity.CargoCategoryEntity;

import com.skydss.module.skydssdatacenter.cargo.entity.CargoEntity;
import com.skydss.module.skydssdatacenter.cargo.mapper.CargoCategoryMapper;
import com.skydss.module.skydssdatacenter.cargo.query.CargoCategoryQuery;
import com.skydss.module.skydssdatacenter.cargo.service.CargoCategoryService;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 货物分类
 *
 * @author YLP
 * @since 1.0.0 2024-08-28
 */
@Service
@AllArgsConstructor
public class CargoCategoryServiceImpl extends ServiceImpl<CargoCategoryMapper, CargoCategoryEntity> implements CargoCategoryService {

    @Autowired
    private CargoCategoryMapper cargoCategoryMapper;

    @Override
    public IPage<CargoCategoryEntity> getCargoCategorysPage(CargoCategoryQuery query) {
        IPage<CargoCategoryEntity> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<CargoCategoryEntity > mpjlambdaWrapper = new MPJLambdaWrapper<CargoCategoryEntity >()
                .selectAll(CargoCategoryEntity.class)
                .like(query.getName()!=null, CargoCategoryEntity::getName, query.getName())
                .like(query.getEngName()!=null, CargoCategoryEntity::getEngName, query.getEngName())
                .like(query.getCode()!=null, CargoCategoryEntity::getCode, query.getCode())
                .like(query.getParentCode()!=null, CargoCategoryEntity::getParentCode, query.getParentCode())
                .like(query.getGrade()!=null, CargoCategoryEntity::getGrade, query.getGrade());
        IPage<CargoCategoryEntity> page1 =this.page(page, mpjlambdaWrapper);
        return page1;
    }

    @Override
    public List<CargoCategoryEntity> getCargoCategorysList(CargoCategoryQuery query) {
        MPJLambdaWrapper<CargoCategoryEntity > mpjlambdaWrapper = new MPJLambdaWrapper<CargoCategoryEntity >()
                .selectAll(CargoCategoryEntity.class)
                .like(query.getName()!=null, CargoCategoryEntity::getName, query.getName())
                .like(query.getEngName()!=null, CargoCategoryEntity::getEngName, query.getEngName())
                .like(query.getCode()!=null, CargoCategoryEntity::getCode, query.getCode())
                .like(query.getParentCode()!=null, CargoCategoryEntity::getParentCode, query.getParentCode())
                .like(query.getGrade()!=null, CargoCategoryEntity::getGrade, query.getGrade());
        List<CargoCategoryEntity> list = cargoCategoryMapper.selectList(mpjlambdaWrapper);
        return list;
    }

    @Override
    public CargoCategoryEntity getInfoById(String id) {
        CargoCategoryEntity entity = cargoCategoryMapper.selectById(id);
        return entity;
    }

    @Override
    public int saveCargoCategory(CargoCategoryEntity cargoCategory) {
        int rows = cargoCategoryMapper.insert(cargoCategory);
        return rows;
    }

    @Override
    public int updateCargoCategory(CargoCategoryEntity cargoCategory) {
        int rows = cargoCategoryMapper.updateById(cargoCategory);
        return rows;
    }

    @Override
    public int importCargoCategory(List<CargoCategoryEntity> list, boolean updateSupport, String operName) {
        int successNum = 0;
        if (CollectionUtils.isNotEmpty(list)) {
            for (CargoCategoryEntity entity : list) {
                successNum= cargoCategoryMapper.insert(entity);
                successNum++;
            }
        }
        System.out.println(successNum);

        return successNum;
    }
}