package com.skydss.manage.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.manage.entity.AirspaceLine;
import com.skydss.manage.mapper.AirspaceLineMapper;
import com.skydss.manage.query.AirspaceLineQuery;
import com.skydss.manage.service.IAirspaceLineService;
import com.skydss.common.core.utils.file.KmlUtils;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 航线
 *
 * @author yjh 
 * @since 2024-11-26
 */
@Service
public class AirspaceLineServiceImpl extends ServiceImpl<AirspaceLineMapper, AirspaceLine> implements IAirspaceLineService {

    private static final String KML_NAMESPACE = "http://earth.google.com/kml/2.1";

    @Autowired
    private AirspaceLineMapper airspaceLineMapper;

    @Override
    public IPage<AirspaceLine> getAirspaceLinesPage(AirspaceLineQuery query) {
        IPage<AirspaceLine> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<AirspaceLine> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(query.getName())) {
            queryWrapper.like(AirspaceLine::getName, query.getName());
        }

        if (StringUtils.isNotEmpty(query.getStatus())) {
            queryWrapper.eq(AirspaceLine::getStatus, query.getStatus());
        }

        if (StringUtils.isNotEmpty(query.getAirspaceRouteId())) {
            queryWrapper.eq(AirspaceLine::getAirspaceRouteId, query.getAirspaceRouteId());
        }

        // 根据 sortOrder 决定排序方式
        if ("ASC".equalsIgnoreCase(query.getTimeSortOrder())) {
            queryWrapper.orderByAsc(AirspaceLine::getUpdateTime);
        } else if ("DESC".equalsIgnoreCase(query.getTimeSortOrder())) {
            queryWrapper.orderByDesc(AirspaceLine::getUpdateTime);
        }

        page = this.page(page, queryWrapper);
        return page;
    }

    @Override
    public AirspaceLine getInfoById(String id) {
        AirspaceLine airspaceLine = airspaceLineMapper.selectById(id);
        return airspaceLine;
    }

    @Override
    public int saveAirspaceLine(AirspaceLine airspaceLine) {
        airspaceLine.setIsLocked(0);
        int rows = airspaceLineMapper.insert(airspaceLine);
        return rows;
    }

    @Override
    public String getSaveAirspaceLine(AirspaceLine airspaceLine) {
        airspaceLine.setIsLocked(0);
        airspaceLineMapper.insert(airspaceLine);
        return airspaceLine.getId();
    }

    @Override
    public int updateAirspaceLine(AirspaceLine airspaceLine) {
        UpdateWrapper<AirspaceLine> updateWrapper = new UpdateWrapper<>();
        int rows = airspaceLineMapper.updateById(airspaceLine);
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
                Element polygon = KmlUtils.getFirstChildElementByTagNameNS(placemark, "LineString", KML_NAMESPACE);
                if (polygon == null) {
                    continue; // 若不包含 Polygon 元素，则跳过该 Placemark
                }
                AirspaceLine airspaceLine = new AirspaceLine();
                // 解析基本信息
                airspaceLine.setName(KmlUtils.getElementText(placemark, "name", KML_NAMESPACE));
                airspaceLine.setId(UUID.randomUUID().toString());
                airspaceLine.setIsLocked(0);
                airspaceLine.setStatus("草稿");
                // 解析几何对象（多边形/线）
                String metadata =  KmlUtils.parseGeometry(placemark, styleMaps, styles);
                airspaceLine.setMetadata(metadata);
                System.out.println("解析结果：" + airspaceLine);
                // 插入数据库
                totalInserted += airspaceLineMapper.insert(airspaceLine);
            }
            return totalInserted;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }

    }


}