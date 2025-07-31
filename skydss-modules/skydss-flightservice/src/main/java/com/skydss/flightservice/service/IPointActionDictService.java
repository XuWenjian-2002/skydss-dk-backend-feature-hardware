package com.skydss.flightservice.service;

import com.skydss.flightservice.domain.entity.PointActionDictEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.flightservice.domain.vo.PointActionDictVO;

import java.util.List;

/**
 * 航点动作字典表，记录航点动作的编码及相关信息
 *
 * @author yjh 
 * @since 2025-07-04
 */
public interface IPointActionDictService extends IService<PointActionDictEntity> {

    PointActionDictEntity getInfoById(String id);

    int savePointActionDict(PointActionDictEntity pointActionDictEntity);

    int updatePointActionDict(PointActionDictEntity pointActionDictEntity);

    List<PointActionDictVO> listAll();

}