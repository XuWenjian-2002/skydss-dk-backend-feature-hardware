package com.skydss.dataaccessplatform.flision.service;

import com.baomidou.mybatisplus.core.metadata.IPage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.dataaccessplatform.flision.dto.FlisionDockQuery;
import com.skydss.dataaccessplatform.flision.entity.FlisionDock;

import java.util.List;

/**
 * 1
 *
 * @author yjh 
 * @since 2024-11-20
 */
public interface IFlisionDockService  extends IService<FlisionDock> {

      List<FlisionDock> getFlisionDocksPage(FlisionDockQuery query);


}