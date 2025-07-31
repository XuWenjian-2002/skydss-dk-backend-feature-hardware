package com.skydss.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.system.domain.SysDeptNew;
import com.skydss.system.mapper.SysDeptNewMapper;
import com.skydss.system.query.SysDeptNewQuery;
import com.skydss.system.service.ISysDeptNewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 新部门表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-03-17
 */
@Service
public class SysDeptNewServiceImpl extends ServiceImpl<SysDeptNewMapper, SysDeptNew> implements ISysDeptNewService {

    @Autowired
    private SysDeptNewMapper sysDeptNewMapper;

    @Override
    public IPage<SysDeptNew> getSysDeptNewsPage(SysDeptNewQuery query) {
        IPage<SysDeptNew> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SysDeptNew> queryWrapper = new LambdaQueryWrapper<>();
        IPage<SysDeptNew> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public SysDeptNew getInfoById(String id) {
        SysDeptNew sysDeptNew = sysDeptNewMapper.selectById(id);
        return sysDeptNew;
    }

    @Override
    public int saveSysDeptNew(SysDeptNew sysDeptNew) {

        // 检查部门编码是否唯一
        if (isDeptCodeExists(sysDeptNew.getDeptCode())) {
            throw new IllegalArgumentException("部门编码已存在");
        }

        if (StringUtils.isEmpty(sysDeptNew.getDeptParentId())){
            sysDeptNew.setDeptParentId("0");
        }
        int rows = sysDeptNewMapper.insert(sysDeptNew);
        return rows;
    }

    @Override
    public int updateSysDeptNew(SysDeptNew sysDeptNew) {
        UpdateWrapper<SysDeptNew> updateWrapper = new UpdateWrapper<>();
        int rows = sysDeptNewMapper.updateById(sysDeptNew);
        return rows;
    }

    private boolean isDeptCodeExists(String code) {
        // 查询数据库中是否存在相同的msn
        MPJLambdaWrapper<SysDeptNew> lambdaWrapper = new MPJLambdaWrapper<SysDeptNew>()
                .eq(SysDeptNew::getDeptCode, code)
                .eq(SysDeptNew::getDeleted, 0);
        long count = sysDeptNewMapper.selectCount(lambdaWrapper);
        return count > 0;
    }

}