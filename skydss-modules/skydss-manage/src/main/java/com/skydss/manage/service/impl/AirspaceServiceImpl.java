package com.skydss.manage.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.manage.entity.Airspace;
import com.skydss.manage.mapper.AirspaceMapper;
import com.skydss.manage.query.AirspaceQuery;
import com.skydss.manage.service.IAirspaceService;
import com.skydss.common.core.utils.file.KmlUtils;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 空域信息
 *
 * @author yjh 
 * @since 2024-09-18
 */
@Service
public class AirspaceServiceImpl extends ServiceImpl<AirspaceMapper, Airspace> implements IAirspaceService {

    private static final String KML_NAMESPACE = "http://earth.google.com/kml/2.1";

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private AirspaceMapper airspaceMapper;

//    private final Map<String, Element> styleMaps = new HashMap<>(); // StyleMap id 到元素的映射
//    private final Map<String, Element> styles = new HashMap<>(); // Style id 到元素的映射

    @Override
    public IPage<Airspace> getAirspacesPage(AirspaceQuery query) {
        IPage<Airspace> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Airspace> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(query.getAirspaceTypeCode())) {
            queryWrapper.eq(Airspace::getAirspaceTypeCode, query.getAirspaceTypeCode());
        }
        if (StringUtils.isNotBlank(query.getName())) {
            queryWrapper.like(Airspace::getName, query.getName());
        }
        if (query.getIsEnable() != null) {
            queryWrapper.eq(Airspace::getIsEnable, query.getIsEnable());
        }
        IPage<Airspace> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public Airspace getInfoById(String id) {
        Airspace airspace = airspaceMapper.selectById(id);
        return airspace;
    }

    @Override
    public int saveAirspace(Airspace airspace) {
        airspace.setIsEnable(1);
        int rows = airspaceMapper.insert(airspace);
        return rows;
    }

    @Override
    public int updateAirspace(Airspace airspace) {
        UpdateWrapper<Airspace> updateWrapper = new UpdateWrapper<>();
        int rows = airspaceMapper.updateById(airspace);
        return rows;
    }

    @Override
    public int handleFile(MultipartFile file){
        if (file == null || file.isEmpty()) {
            return 0;
        }
        try (InputStream inputStream = file.getInputStream()) {
            Document document = KmlUtils.parseKML(inputStream);
            Map<String, Element> styleMaps = KmlUtils.parseStyleMaps(document);
            Map<String, Element> styles = KmlUtils.parseStyles(document);
            NodeList placemarkNodes = document.getElementsByTagNameNS(KML_NAMESPACE, "Placemark");
            int totalInserted = 0;
            for (int i = 0; i < placemarkNodes.getLength(); i++) {
                Element placemark = (Element) placemarkNodes.item(i);
                // 检查 Placemark 下是否包含 Polygon 元素
                Element polygon =  KmlUtils.getFirstChildElementByTagNameNS(placemark, "Polygon", KML_NAMESPACE);
                if (polygon == null) {
                    continue; // 若不包含 Polygon 元素，则跳过该 Placemark
                }
                Airspace airspace = new Airspace();
                // 解析基本信息
                airspace.setName(KmlUtils.getElementText(placemark, "name", KML_NAMESPACE));
                airspace.setId(UUID.randomUUID().toString());
                airspace.setAirspaceTypeCode(String.valueOf(5));
                airspace.setIsEnable(1);
                // 解析几何对象（多边形/线）
                String metadata = KmlUtils.parseGeometry(placemark, styleMaps, styles);
                airspace.setMetadata(metadata);
                System.out.println("解析结果：" + airspace);
                // 插入数据库
                totalInserted += airspaceMapper.insert(airspace);
            }
            return totalInserted;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }

    }



}