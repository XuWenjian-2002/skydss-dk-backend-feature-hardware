package com.skydss.dataaccessplatform.flision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.dataaccessplatform.flision.dto.FlisionRcQuery;
import com.skydss.dataaccessplatform.flision.entity.FlisionRc;

import java.util.List;

/**
 * 1
 *
 * @author yjh
 * @since 2024-11-20
 */
public interface IFlisionRcService extends IService<FlisionRc> {

      List<FlisionRc> getFlisionRcsPage(FlisionRcQuery query);


}