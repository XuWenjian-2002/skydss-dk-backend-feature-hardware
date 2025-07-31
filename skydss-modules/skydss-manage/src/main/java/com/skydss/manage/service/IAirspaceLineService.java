package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.AirspaceLineQuery;
import com.skydss.manage.entity.AirspaceLine;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 航线
 *
 * @author yjh 
 * @since 2024-11-26
 */
public interface IAirspaceLineService extends IService<AirspaceLine> {

    IPage<AirspaceLine> getAirspaceLinesPage(AirspaceLineQuery query);

    AirspaceLine getInfoById(String id);

    int saveAirspaceLine(AirspaceLine airspaceLine);

    String getSaveAirspaceLine(AirspaceLine airspaceLine);

    int updateAirspaceLine(AirspaceLine airspaceLine);

    int handleFile(MultipartFile file) throws IOException;
}