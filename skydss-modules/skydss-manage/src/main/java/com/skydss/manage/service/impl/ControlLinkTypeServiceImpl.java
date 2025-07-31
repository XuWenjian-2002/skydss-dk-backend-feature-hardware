package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.manage.entity.ControlLinkType;
import com.skydss.manage.query.ControlLinkTypeQuery;
import com.skydss.manage.mapper.ControlLinkTypeMapper;
import com.skydss.manage.service.IControlLinkTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他
 *
 * @author yjh 
 * @since 2024-08-26
 */
@Service
public class ControlLinkTypeServiceImpl extends ServiceImpl<ControlLinkTypeMapper, ControlLinkType> implements IControlLinkTypeService {

    @Autowired
    private ControlLinkTypeMapper controlLinkTypeMapper;

    @Override
    public IPage<ControlLinkType> getControlLinkTypesPage(ControlLinkTypeQuery query) {
        IPage<ControlLinkType> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<ControlLinkType> queryWrapper = new LambdaQueryWrapper<>();
        IPage<ControlLinkType> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public ControlLinkType getInfoById(String id) {
        ControlLinkType controlLinkType = controlLinkTypeMapper.selectById(id);
        return controlLinkType;
    }

    @Override
    public int saveControlLinkType(ControlLinkType controlLinkType) {
        int rows = controlLinkTypeMapper.insert(controlLinkType);
        return rows;
    }

    @Override
    public int updateControlLinkType(ControlLinkType controlLinkType) {
        UpdateWrapper<ControlLinkType> updateWrapper = new UpdateWrapper<>();
        int rows = controlLinkTypeMapper.updateById(controlLinkType);
        return rows;
    }

}