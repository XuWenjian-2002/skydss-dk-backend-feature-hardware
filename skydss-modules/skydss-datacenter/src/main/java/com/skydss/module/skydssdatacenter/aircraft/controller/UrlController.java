package com.skydss.module.skydssdatacenter.aircraft.controller;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.module.skydssdatacenter.aircraft.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 获取目录列表
 *
 * @author ylp
 * @date 2024-08-12
 */
@RestController
@RequestMapping("url")
public class UrlController {
    @Autowired
    private UrlService urlService;

    @RequestMapping
    public AjaxResult getList(){

        return AjaxResult.success(urlService.getList());
    }
}
