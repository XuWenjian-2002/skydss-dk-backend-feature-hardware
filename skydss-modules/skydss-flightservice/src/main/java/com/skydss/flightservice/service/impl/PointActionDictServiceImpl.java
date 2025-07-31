package com.skydss.flightservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.flightservice.domain.entity.PointActionDictEntity;
import com.skydss.flightservice.domain.vo.PointActionDictVO;
import com.skydss.flightservice.mapper.PointActionDictMapper;
import com.skydss.flightservice.service.IPointActionDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 航点动作字典表，记录航点动作的编码及相关信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
@Service
public class PointActionDictServiceImpl extends ServiceImpl<PointActionDictMapper, PointActionDictEntity> implements IPointActionDictService {

    @Autowired
    private PointActionDictMapper pointActionDictMapper;

    @Override
    public PointActionDictEntity getInfoById(String id) {
        PointActionDictEntity pointActionDictEntity = pointActionDictMapper.selectById(id);
        return pointActionDictEntity;
    }

    @Override
    public int savePointActionDict(PointActionDictEntity pointActionDictEntity) {
        int rows = pointActionDictMapper.insert(pointActionDictEntity);
        return rows;
    }

    @Override
    public int updatePointActionDict(PointActionDictEntity pointActionDictEntity) {
        UpdateWrapper<PointActionDictEntity> updateWrapper = new UpdateWrapper<>();
        int rows = pointActionDictMapper.updateById(pointActionDictEntity);
        return rows;
    }

    @Override
    public List<PointActionDictVO> listAll() {
        List<PointActionDictEntity> list = this.list();
        List<PointActionDictVO> listVO = list.stream().map(item -> new PointActionDictVO(item)).toList();
        return listVO;
    }

}