package com.skydss.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.manage.query.AirspaceQuery;
import com.skydss.manage.entity.Airspace;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 空域信息
 *
 * @author yjh 
 * @since 2024-09-18
 */
public interface IAirspaceService extends IService<Airspace> {

    IPage<Airspace> getAirspacesPage(AirspaceQuery query);

    Airspace getInfoById(String id);

    int saveAirspace(Airspace airspace);

    int updateAirspace(Airspace airspace);

    int handleFile(MultipartFile file) throws IOException;

}