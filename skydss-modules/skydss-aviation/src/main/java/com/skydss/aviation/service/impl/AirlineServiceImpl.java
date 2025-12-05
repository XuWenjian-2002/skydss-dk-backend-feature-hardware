package com.skydss.aviation.service.impl;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.aviation.config.MinioConfig;
import com.skydss.aviation.domain.Airline;
import com.skydss.aviation.domain.AirlinePoint;
import com.skydss.aviation.domain.entity.AirlineEntity;
import com.skydss.aviation.domain.form.AirlineAddForm;
import com.skydss.aviation.domain.form.AirlineImportForm;
import com.skydss.aviation.domain.form.AirlineQueryForm;
import com.skydss.aviation.domain.form.AirlineUpdateForm;
import com.skydss.aviation.domain.vo.AirlineVO;
import com.skydss.aviation.mapper.AirlineMapper;
import com.skydss.aviation.service.IAirlineService;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.common.core.web.domain.AjaxResult;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.referencing.GeodeticCalculator;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 航线表
 *
 * @author yjh
 * @since 2025-06-24
 */
@Service
@Slf4j
public class AirlineServiceImpl extends ServiceImpl<AirlineMapper, AirlineEntity> implements IAirlineService {

    @Autowired
    private MinioConfig minioConfig;

    @Autowired
    private MinioClient minioClient;

    @Override
    public IPage<AirlineVO> list(AirlineQueryForm airlineForm) {

        LambdaQueryWrapper<AirlineEntity> where = new LambdaQueryWrapper<>();
        where.likeRight(StringUtils.isNotEmpty(airlineForm.getName()), AirlineEntity::getName, airlineForm.getName());
        // 只有当 status 不为 null 时才添加查询条件
        if (airlineForm.getStatus() != null) {
            where.eq(AirlineEntity::getStatus, airlineForm.getStatus());
        }
        where.orderByDesc(AirlineEntity::getStatus).orderByAsc(AirlineEntity::getId);

        IPage<AirlineEntity> page = this.page(new Page<>(airlineForm.getPage(), airlineForm.getSize()), where);
        List<AirlineVO> collect = page.getRecords().stream().map(AirlineVO::new).collect(Collectors.toList());

        IPage<AirlineVO> result = new Page<>(airlineForm.getPage(), airlineForm.getSize());
        BeanUtils.copyProperties(page, result);
        result.setRecords(collect);
        return result;
    }

    @Override
    public List<AirlineVO> listAll() {
        // 获取所有无人机列表
        LambdaQueryWrapper<AirlineEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AirlineEntity::getStatus, "1");
        queryWrapper.orderByDesc(AirlineEntity::getUpdateTime);
        List<AirlineEntity> airlineEntities = this.list(queryWrapper);
        return airlineEntities.stream().map(AirlineVO::new).collect(Collectors.toList());
    }

    @Override
    public AirlineVO getInfoById(Integer id) {
        AirlineEntity entity = this.getById(id);
        if (entity != null) {
            return new AirlineVO(entity);
        }
        return null;
    }

    @Override
    public String add(AirlineAddForm airlineForm, Long userId) {
        if (!this.checkName(airlineForm.getName())) {
            return "当前航线名称已经存在";
        }
        // 验证元数据
        JSONObject metadataJson = airlineForm.getMetadata();
        String validationResult = validateAirlinePoints(metadataJson);
        if (!validationResult.isEmpty()) {
            return validationResult;
        }
        double distance = calculateDistance(metadataJson);
        LocalDateTime now = LocalDateTime.now();
        AirlineEntity airline = new AirlineEntity();
        airline.setName(airlineForm.getName());
        airline.setHeightMode(airlineForm.getHeightMode());
        airline.setHeight(airlineForm.getHeight());
        airline.setMetadata(JSONObject.toJSONString(metadataJson));
        airline.setCreateBy(userId);
        airline.setCreateTime(now);
        airline.setDistance(distance);
        airline.setUpdateTime(now);

        return this.save(airline) ? "" : "数据存储失败";
    }

    @Override
    public String update(AirlineUpdateForm airlineForm, Long userId) {
        AirlineEntity airline = this.getOne(new LambdaQueryWrapper<AirlineEntity>().eq(AirlineEntity::getId, airlineForm.getId()));
        if (Objects.isNull(airline)) {
            return "数据不存在";
        }
        /*if (!airlineForm.getName().equals(airline.getName())) {
            return "航线名称不能更新";
        }*/

        // 验证元数据
        JSONObject metadataJson = airlineForm.getMetadata();
        String validationResult = validateAirlinePoints(metadataJson);
        if (!validationResult.isEmpty()) {
            return validationResult;
        }

        double distance = calculateDistance(metadataJson);
        airline.setName(airlineForm.getName());
        airline.setMetadata(JSONObject.toJSONString(metadataJson));
        airline.setHeightMode(airlineForm.getHeightMode());
        airline.setHeight(airlineForm.getHeight());
        airline.setUpdateBy(userId);
        airline.setUpdateTime(LocalDateTime.now());
        airline.setDistance(distance);
        return this.updateById(airline) ? "" : "数据更新失败";
    }

    @Override
    public String updateStatus(Long id, Integer status, Long userId) {
        AirlineEntity airline = this.getOne(new LambdaQueryWrapper<AirlineEntity>().eq(AirlineEntity::getId, id));
        if (Objects.isNull(airline)) {
            return "数据不存在";
        }
        if (airline.getStatus().equals(status)) {
            return "";
        }
        if (status != 1 && status != 0) {
            return "状态数据有误，仅支持启用与停用";
        }

        airline.setStatus(status);
        airline.setUpdateBy(userId);
        airline.setUpdateTime(LocalDateTime.now());

        return this.updateById(airline) ? "" : "状态数据更新失败";
    }

    @Override
    public String updateName(Long id, String name, Long userid) {
        AirlineEntity airline = this.getOne(new LambdaQueryWrapper<AirlineEntity>().eq(AirlineEntity::getId, id));
        if (Objects.isNull(airline)) {
            return "数据不存在";
        }
        if (name.equals(airline.getName())) {
            return "";
        }
        if (!this.checkName(name)) {
            return "当前航线名称已经存在";
        }
        airline.setName(name);
        airline.setUpdateBy(userid);
        airline.setUpdateTime(LocalDateTime.now());
        return this.updateById(airline) ? "" : "数据更新失败";
    }

    @Override
    public AjaxResult importAirlineByExcel(MultipartFile file, Long userId) {

        List<AirlineImportForm> dataList;
        // 用于存储航线名称和航线对象的映射
        Map<String, Airline> airlineMap = new LinkedHashMap<>();

        try {
            // 读取Excel数据
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());

            // 验证是否使用了正确的模板（检查表头是否匹配）
            List<Object> actualHeaders = reader.readRow(2); // 读取第2行作为表头（索引从0开始）
            List<String> expectedHeaders = Arrays.asList("航线名称", "高度模式", "航点经度", "航点纬度", "航点高度");

            // 检查表头是否完全匹配
            if (!actualHeaders.containsAll(expectedHeaders) || actualHeaders.size() != expectedHeaders.size()) {
                return AjaxResult.error("导入失败，请使用指定的模板文件");
            }

            Map<String, String> headerAlias = new HashMap<>();
            headerAlias.put("航线名称", "name");
            headerAlias.put("高度模式", "heightMode");
            headerAlias.put("航点经度", "longitude");
            headerAlias.put("航点纬度", "latitude");
            headerAlias.put("航点高度", "height");
            reader.setHeaderAlias(headerAlias);
            dataList = reader.read(2, 3, AirlineImportForm.class);

            // 遍历Excel数据行
            for (int i = 0; i < dataList.size(); i++) {
                AirlineImportForm airlineImportForm = dataList.get(i);
                String name = airlineImportForm.getName();
                String heightMode = airlineImportForm.getHeightMode();
                String longitude = airlineImportForm.getLongitude();
                String latitude = airlineImportForm.getLatitude();
                String height = airlineImportForm.getHeight();

                if (StringUtils.isBlank(name)) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 航线名称不能为空");
                }
                if ("模板示例".equals(name)) {
                    continue; // 跳过当前迭代，继续下一次循环
                }
                if (!this.checkName(name)) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 航线名称已经存在");
                }
                if (StringUtils.isBlank(heightMode)) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 高度模式不能为空");
                }
                if (StringUtils.isBlank(longitude)) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 航点经度不能为空");
                }
                if (StringUtils.isBlank(latitude)) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 航点纬度不能为空");
                }
                if (StringUtils.isBlank(height)) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 航点高度不能为空");
                }

                // 验证经纬度和高度是否为数字
                try {
                    Double.parseDouble(longitude);
                    Double.parseDouble(latitude);
                    Double.parseDouble(height);
                } catch (NumberFormatException e) {
                    return AjaxResult.error("导入失败，第" + (i + 4) + "行: 经纬度或高度不是有效的数字");
                }

                // 将当前行的航点添加到对应航线
                Airline airline = airlineMap.get(name);
                if (airline == null) {
                    airline = new Airline();
                    airline.setName(name);
                    airline.setHeightMode(heightMode);
                    airline.setPoints(new ArrayList<>());
                    airlineMap.put(name, airline);
                }

                // 创建航点对象
                AirlinePoint airlinePoint = new AirlinePoint();
                airlinePoint.setLongitude(Double.parseDouble(longitude));
                airlinePoint.setLatitude(Double.parseDouble(latitude));
                airlinePoint.setHeight(Double.parseDouble(height));

                // 验证同一航线的高度类型是否一致
                if (!airline.getHeightMode().equals(heightMode)) {
                    return AjaxResult.error("导入失败，第" + (i + 2) + "行: 航线名称与前面重复，但高度类型不一致");
                }
                // 添加航点对象到Airline对象中
                airline.getPoints().add(airlinePoint);

            }

        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return AjaxResult.error("导入失败，数据格式存在问题，无法读取");
        }

        // 校验：检查每个航线的航点数量是否至少为2个
        List<String> invalidAirlines = new ArrayList<>();
        for (Map.Entry<String, Airline> entry : airlineMap.entrySet()) {
            String airlineName = entry.getKey();
            List<AirlinePoint> points = entry.getValue().getPoints();
            if (points.size() < 2) {
                invalidAirlines.add(airlineName);
            }
        }
        if (!invalidAirlines.isEmpty()) {
            return AjaxResult.error("导入失败，航线[" + String.join(", ", invalidAirlines) + "]的航点数量不足2个，请检查后重新导入");
        }

        // 转换为列表并保存到数据库
        List<Airline> airlines = new ArrayList<>(airlineMap.values());
        if (airlines.isEmpty()) {
            return AjaxResult.error("导入失败，数据为空");
        }

        List<AirlineEntity> entities = new ArrayList<>();
        for (Airline airline : airlines) {
            //convertToEntity 方法用于转换
            entities.add(convertToEntity(airline, userId));
        }
        boolean b = this.saveBatch(entities);

        if (!b) {
            log.error("导入失败，数据保存失败");
            return AjaxResult.error("导入失败，数据保存失败");
        } else {
            List<AirlineVO> collect = entities.stream().map(AirlineVO::new).collect(Collectors.toList());
            log.info("导入成功，已导入" + airlines.size() + "条航线");
            return AjaxResult.success("导入成功，已导入" + airlines.size() + "条航线", collect);
        }
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) {
        // 从存储系统获取文件
        try(InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object("aviation/航线导入模板.xlsx")
                        .build());
            OutputStream outputStream = response.getOutputStream()) {
            String encodedFilename = URLEncoder.encode("航线导入模板.xlsx", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFilename);
            response.setHeader("Cache-Control", "no-cache");

            // 写入输出流
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();

        } catch (Exception e) {
            log.error("下载航线导入模板失败", e);
            throw new ServiceException("下载航线导入模板失败：" + e.getMessage());
        }
    }

    private Boolean checkName(String name) {
        LambdaQueryWrapper<AirlineEntity> where = new LambdaQueryWrapper<>();
        where.eq(AirlineEntity::getName, name);
        List<AirlineEntity> list = this.list(where);
        return list.isEmpty();
    }

    /**
     * 校验 metadata 中的航点数据是否合法
     *
     * @param metadataJson 航线元数据 JSON 对象
     * @return 校验结果信息，空字符串表示校验通过
     */
    private String validateAirlinePoints(JSONObject metadataJson) {
        if (metadataJson == null || !metadataJson.containsKey("positions")) {
            return "metadata 中缺少 positions 内容";
        }

        List<JSONObject> positions = metadataJson.getJSONArray("positions").toJavaList(JSONObject.class);
        if (positions == null || positions.size() < 2) {
            return "positions 数据至少需要包含两个航点";
        }

        for (int i = 0; i < positions.size(); i++) {
            JSONObject point = positions.get(i);
            Double height = point.getDouble("height");
            Double latitude = point.getDouble("latitude");
            Double longitude = point.getDouble("longitude");

            if (height == null || latitude == null || longitude == null) {
                return "第" + (i + 1) + "个航点数据不完整，必须包含 高度、纬度 和 经度";
            }
        }

        return "";
    }

    /**
     * 计算航线总长度
     *
     * @param metadataJson 航线元数据 JSON 对象
     * @return 航线总长度
     */
    private double calculateDistance(JSONObject metadataJson) {

        // 创建一个地理坐标系对象，使用的是WGS84坐标系统（即GPS所使用的标准地理坐标系）。
        CoordinateReferenceSystem crs = DefaultGeographicCRS.WGS84;
        // 创建一个 GeodeticCalculator 对象 gc，用于在指定的坐标参考系统 crs 下进行地理几何计算。 该对象通常用于计算两点之间的距离、方位角等地理空间信息。
        GeodeticCalculator gc = new GeodeticCalculator(crs);
        double totalLength = 0.0;

        List<JSONObject> positions = metadataJson.getJSONArray("positions").toJavaList(JSONObject.class);

        for (int i = 0; i < positions.size() - 1; i++) {
            JSONObject p1 = positions.get(i);
            JSONObject p2 = positions.get(i + 1);
            Double lon1 = p1.getDouble("longitude");
            Double lat1 = p1.getDouble("latitude");
            Double lon2 = p2.getDouble("longitude");
            Double lat2 = p2.getDouble("latitude");

            // 该设置地理起始点，用于后续的地理计算或路径规划。
            gc.setStartingGeographicPoint(lon1, lat1);
            // 设置地理计算的目标点为第二个坐标点
            gc.setDestinationGeographicPoint(lon2, lat2);
            // 调用 GeodeticCalculator 的 getOrthodromicDistance() 方法，计算两点之间的大地线距离（最短球面距离），单位为米。 即：沿着地球曲率的最短路径长度。
            double distance = gc.getOrthodromicDistance();
            totalLength += distance;
        }

        // 保留两位小数
        return Math.round(totalLength * 100.0) / 100.0;
    }

    private AirlineEntity convertToEntity(Airline airline, Long userId) {
        AirlineEntity entity = new AirlineEntity();
        entity.setName(airline.getName());
//        entity.setHeightMode(airline.getHeightMode());
        List<AirlinePoint> points = airline.getPoints();
        List<JSONObject> pointJsons = new ArrayList<>();
        for (AirlinePoint point : points) {
            JSONObject pointJson = new JSONObject();
            pointJson.put("height", point.getHeight());
            pointJson.put("latitude", point.getLatitude());
            pointJson.put("longitude", point.getLongitude());
            pointJsons.add(pointJson);
        }
        JSONObject metadata = new JSONObject();
        metadata.put("positions", pointJsons);
        String metadataJson = JSONObject.toJSONString(metadata);
        entity.setDistance(calculateDistance(metadata));
        entity.setHeight(airline.getGroundHeight());
        entity.setMetadata(metadataJson);
        entity.setStatus(1);
        entity.setCreateBy(userId);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateBy(userId);
        entity.setUpdateTime(LocalDateTime.now());
        return entity;
    }

}