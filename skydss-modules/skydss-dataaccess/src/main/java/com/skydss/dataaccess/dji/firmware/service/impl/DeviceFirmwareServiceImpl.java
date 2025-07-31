package com.skydss.dataaccess.dji.firmware.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.dji.sdk.cloudapi.device.DockModeCodeEnum;
import com.dji.sdk.cloudapi.device.OsdDock;
import com.dji.sdk.cloudapi.firmware.*;
import com.dji.sdk.cloudapi.firmware.api.AbstractFirmwareService;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.Pagination;
import com.dji.sdk.common.PaginationData;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.MqttReply;
import com.dji.sdk.mqtt.events.EventsDataRequest;
import com.dji.sdk.mqtt.events.TopicEventsRequest;
import com.dji.sdk.mqtt.events.TopicEventsResponse;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.skydss.common.redis.service.DjiRedisService;
import com.skydss.dataaccess.component.mqtt.model.EventsReceiver;
import com.skydss.dataaccess.component.oss.model.OssConfiguration;
import com.skydss.dataaccess.component.oss.service.impl.OssServiceContext;
import com.skydss.common.redis.constant.RedisConst;
import com.skydss.dataaccess.component.websocket.model.BizCodeEnum;
import com.skydss.dataaccess.component.websocket.service.IWebSocketMessageService;
import com.skydss.dataaccess.dji.firmware.dao.IDeviceFirmwareMapper;
import com.skydss.dataaccess.dji.firmware.model.dto.*;
import com.skydss.dataaccess.dji.firmware.model.entity.DeviceFirmwareEntity;
import com.skydss.dataaccess.dji.firmware.model.param.DeviceFirmwareQueryParam;
import com.skydss.dataaccess.dji.firmware.model.param.DeviceFirmwareUploadParam;
import com.skydss.dataaccess.dji.firmware.service.IDeviceFirmwareService;
import com.skydss.dataaccess.dji.firmware.service.IFirmwareModelService;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDTO;
import com.skydss.dataaccess.dji.manage.model.enums.UserTypeEnum;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @version 1.2
 */
@Service
@Slf4j
public class DeviceFirmwareServiceImpl extends AbstractFirmwareService implements IDeviceFirmwareService {

    @Autowired
    private IDeviceFirmwareMapper mapper;

    @Autowired
    private IWebSocketMessageService webSocketMessageService;

    @Autowired
    private OssServiceContext ossServiceContext;

    @Autowired
    private IFirmwareModelService firmwareModelService;

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private DjiRedisService djiRedisService;

    /**
     * 创建设备OTA升级任务。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param workspaceId 工作空间ID，用于标识当前的工作区
     * @param upgradeDTOS 包含需要升级的设备信息列表
     * @return 返回HttpResultResponse对象，表示操作结果
     */
    @Override
    public HttpResultResponse createDeviceOtaJob(String workspaceId, List<DeviceFirmwareUpgradeDTO> upgradeDTOS) {
        // 获取需要进行OTA升级的设备列表
        List<OtaCreateDevice> deviceOtaFirmwares = getDeviceOtaFirmware(workspaceId, upgradeDTOS);

        // 如果没有找到需要升级的设备，则返回错误响应
        if (deviceOtaFirmwares.isEmpty()) {
            return HttpResultResponse.error();
        }

        // 检查设备是否在线
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(deviceOtaFirmwares.get(0).getSn());
        if (deviceOpt.isEmpty()) {
            throw new RuntimeException("Device is offline.");
        }

        // 获取设备信息
        DeviceDTO device = deviceOpt.get();

        // 确定网关序列号
        String gatewaySn = DeviceDomainEnum.DOCK == device.getDomain() ? device.getDeviceSn() : device.getParentSn();

        // 检查OTA升级条件是否满足
        checkOtaConditions(gatewaySn);

        // 创建OTA任务并发送请求
        TopicServicesResponse<ServicesReplyData<OtaCreateResponse>> response = otaCreate(
                SDKManager.getDeviceSDK(gatewaySn), new OtaCreateRequest().setDevices(deviceOtaFirmwares));

        // 获取服务回复数据和业务ID
        ServicesReplyData<OtaCreateResponse> serviceReply = response.getData();
        String bid = response.getBid();

        // 如果创建OTA任务失败，则返回错误响应
        if (!serviceReply.getResult().isSuccess()) {
            return HttpResultResponse.error(serviceReply.getResult());
        }

        // 记录需要更新状态的设备
        deviceOtaFirmwares.forEach(deviceOta -> deviceRedisService.setFirmwareUpgrading(deviceOta.getSn(),
                EventsReceiver.<OtaProgress>builder().bid(bid).sn(deviceOta.getSn()).build()));

        // 返回成功响应
        return HttpResultResponse.success();
    }

    /**
     * 根据工作空间ID、设备名称和固件版本查询设备固件信息。
     *
     * @param workspaceId 工作空间ID，用于指定查询的固件所属的工作空间。
     * @param deviceName  设备名称，用于进一步筛选特定设备的固件信息。
     * @param version     固件版本，用于精确匹配查询的固件版本。
     * @return 返回一个包含设备固件信息的Optional对象。如果查询结果为空，则返回空的Optional。
     */
    @Override
    public Optional<DeviceFirmwareDTO> getFirmware(String workspaceId, String deviceName, String version) {
        // 构建查询条件，筛选符合条件的设备固件实体：
        // 1. 工作空间ID匹配；
        // 2. 固件版本匹配；
        // 3. 固件状态为启用（true）。
        return Optional.ofNullable(entity2Dto(mapper.selectOne(
                new LambdaQueryWrapper<DeviceFirmwareEntity>()
                        .eq(DeviceFirmwareEntity::getWorkspaceId, workspaceId)
                        .eq(DeviceFirmwareEntity::getFirmwareVersion, version)
                        .eq(DeviceFirmwareEntity::getStatus, 1),
                deviceName)));
    }

    /**
     * 获取指定设备的最新固件发布说明。
     *
     * @param deviceName 设备名称，用于查询对应的固件信息。
     * @return 包含最新固件发布说明的 Optional 对象。如果未找到符合条件的固件信息，则返回空的 Optional。
     */
    @Override
    public Optional<DeviceFirmwareNoteDTO> getLatestFirmwareReleaseNote(String deviceName) {
        // 构建查询条件：筛选状态为 true 的固件，并按发布日期和固件版本降序排序。
        return Optional.ofNullable(entity2NoteDto(mapper.selectOne(
                Wrappers.lambdaQuery(DeviceFirmwareEntity.class)
                        .eq(DeviceFirmwareEntity::getStatus, 1)
                        .orderByDesc(DeviceFirmwareEntity::getReleaseDate, DeviceFirmwareEntity::getFirmwareVersion),
                deviceName)));
    }

    /**
     * 根据工作空间ID和设备固件升级信息列表，生成OTA设备固件升级任务列表。
     *
     * @param workspaceId 工作空间ID，用于标识当前操作的工作空间。
     * @param upgradeDTOS 设备固件升级信息列表，包含设备序列号、设备名称、产品版本等信息。
     * @return 返回一个包含OTA设备固件升级任务的列表，每个任务对应一个设备的升级信息。
     * @throws IllegalArgumentException 如果设备离线或指定的固件版本不存在或不可用，则抛出异常。
     */
    @Override
    public List<OtaCreateDevice> getDeviceOtaFirmware(String workspaceId, List<DeviceFirmwareUpgradeDTO> upgradeDTOS) {
        // 初始化OTA设备固件升级任务列表
        List<OtaCreateDevice> deviceOtaList = new ArrayList<>();

        // 遍历每个设备的固件升级信息
        upgradeDTOS.forEach(upgradeDevice -> {
            // 检查设备是否在线，如果设备离线则抛出异常
            boolean exist = deviceRedisService.checkDeviceOnline(upgradeDevice.getSn());
            if (!exist) {
                throw new IllegalArgumentException("Device is offline.");
            }

            // 获取设备对应的固件信息，如果固件版本不存在或不可用则抛出异常
            Optional<DeviceFirmwareDTO> firmwareOpt = this.getFirmware(
                    workspaceId, upgradeDevice.getDeviceName(), upgradeDevice.getProductVersion());
            if (firmwareOpt.isEmpty()) {
                throw new IllegalArgumentException("This firmware version does not exist or is not available.");
            }

            // 将固件信息转换为OTA设备创建对象，并设置相关属性
            OtaCreateDevice ota = dto2OtaCreateDto(firmwareOpt.get());
            ota.setSn(upgradeDevice.getSn());
            ota.setFirmwareUpgradeType(FirmwareUpgradeTypeEnum.find(upgradeDevice.getFirmwareUpgradeType()));

            // 将生成的OTA设备对象添加到任务列表中
            deviceOtaList.add(ota);
        });

        // 返回最终的OTA设备固件升级任务列表
        return deviceOtaList;
    }

    /**
     * 处理OTA升级进度的事件请求。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param request 包含网关信息、业务ID、方法名以及OTA进度数据的请求对象。
     *                - request.getGateway(): 获取设备序列号（SN）。
     *                - request.getBid(): 获取业务ID。
     *                - request.getMethod(): 获取请求方法名。
     *                - request.getData(): 获取包含输出和结果的OTA进度数据。
     * @param headers 消息头，包含与请求相关的元数据（当前未使用）。
     * @return 返回一个包含MQTT回复的响应对象。如果设备不存在或处理失败，可能返回null。
     */
    @Override
    public TopicEventsResponse<MqttReply> otaProgress(TopicEventsRequest<EventsDataRequest<OtaProgress>> request, MessageHeaders headers) {
        // 提取设备序列号（SN）
        String sn = request.getGateway();

        // 构建事件接收器对象，设置业务ID、输出数据和结果信息
        EventsReceiver<OtaProgress> eventsReceiver = new EventsReceiver<OtaProgress>()
                .setBid(request.getBid())
                .setOutput(request.getData().getOutput())
                .setResult(request.getData().getResult());

        // 记录OTA升级进度的日志信息
        log.info("SN: {}, {} ===> Upgrading progress: {}",
                sn, request.getMethod(), eventsReceiver.getOutput().getProgress());

        // 如果结果不成功，记录错误日志
        if (!eventsReceiver.getResult().isSuccess()) {
            log.error("SN: {}, {} ===> Error: {}", sn, request.getMethod(), eventsReceiver.getResult());
        }

        // 从Redis缓存中获取设备在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(sn);
        if (deviceOpt.isEmpty()) {
            // 如果设备不存在，直接返回null
            return null;
        }

        // 获取OTA进度状态枚举值
        OtaProgressStatusEnum statusEnum = eventsReceiver.getOutput().getStatus();
        DeviceDTO device = deviceOpt.get();

        // 处理主设备的OTA进度
        handleProgress(device.getWorkspaceId(), sn, eventsReceiver, statusEnum.isEnd());

        // 处理子设备的OTA进度（如果有）
        handleProgress(device.getWorkspaceId(), device.getChildDeviceSn(), eventsReceiver, statusEnum.isEnd());

        // 返回成功的MQTT回复响应
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理飞行安全数据库升级进度的方法。todo
     * 适用于DJI Dock 3
     *
     * @param request 包含网关信息、业务ID、方法名以及OTA进度数据的请求对象。
     *                - request.getGateway(): 获取设备序列号（SN）。
     *                - request.getBid(): 获取业务ID。
     *                - request.getMethod(): 获取请求方法名。
     *                - request.getData(): 获取包含输出和结果的OTA进度数据。
     * @param headers 消息头，包含与请求相关的元数据（当前未使用）。
     * @return 返回一个包含MQTT回复的响应对象。如果设备不存在或处理失败，可能返回null。
     */
    @Override
    public TopicEventsResponse<MqttReply> flysafeDatabaseUpgrade(TopicEventsRequest<EventsDataRequest<FlysafeDatabaseUpgrade>> request, MessageHeaders headers) {
        // 提取设备序列号（SN）
        String sn = request.getGateway();

        // 构建事件接收器对象，设置业务ID、输出数据和结果信息
        EventsReceiver<FlysafeDatabaseUpgrade> eventsReceiver = new EventsReceiver<FlysafeDatabaseUpgrade>()
                .setBid(request.getBid())
                .setOutput(request.getData().getOutput())
                .setResult(request.getData().getResult());

        // 记录OTA升级进度的日志信息
        log.info("SN: {}, {} ===> Upgrading progress: {}",
                sn, request.getMethod(), eventsReceiver.getOutput().getProgress());

        // 如果结果不成功，记录错误日志
        if (!eventsReceiver.getResult().isSuccess()) {
            log.error("SN: {}, {} ===> Error: {}", sn, request.getMethod(), eventsReceiver.getResult());
        }

        // 从Redis缓存中获取设备在线状态
        Optional<DeviceDTO> deviceOpt = deviceRedisService.getDeviceOnline(sn);
        if (deviceOpt.isEmpty()) {
            // 如果设备不存在，直接返回null
            return null;
        }

        // 返回成功的MQTT回复响应
        return new TopicEventsResponse<MqttReply>().setData(MqttReply.success());
    }

    /**
     * 处理固件升级进度。
     */
    private void handleProgress(String workspaceId, String sn, EventsReceiver<OtaProgress> events, boolean isEnd) {
        //检查Redis中是否存在该设备的固件升级进度缓存。如果不存在，则直接返回，不进行任何处理。
        boolean upgrade = deviceRedisService.getFirmwareUpgradingProgress(sn).isPresent();
        if (!upgrade) {
            return;
        }
        if (isEnd) {
            // 如果是升级结束状态：升级完成后删除Redis中的缓存
            deviceRedisService.delFirmwareUpgrading(sn);
        } else {
            // 如果升级未结束：更新Redis中设备的升级进度
            deviceRedisService.setFirmwareUpgrading(sn, events);
        }
        //设置事件接收器中的设备序列号（SN）。
        events.setSn(sn);
        //通过WebSocket向指定工作空间内的WEB用户广播OTA升级进度信息。
        webSocketMessageService.sendBatch(workspaceId, UserTypeEnum.WEB.getVal(), BizCodeEnum.OTA_PROGRESS.getCode(), events);
    }

    @Override
    public Boolean checkFileExist(String workspaceId, String fileMd5) {
        return djiRedisService.checkExist(RedisConst.FILE_UPLOADING_PREFIX + workspaceId + fileMd5) ||
                mapper.selectCount(new LambdaQueryWrapper<DeviceFirmwareEntity>()
                    .eq(DeviceFirmwareEntity::getWorkspaceId, workspaceId)
                    .eq(DeviceFirmwareEntity::getFileMd5, fileMd5))
                > 0;
    }

    @Override
    public PaginationData<DeviceFirmwareDTO> getAllFirmwarePagination(String workspaceId, DeviceFirmwareQueryParam param) {
        Page<DeviceFirmwareEntity> page = mapper.selectPage(new Page<>(param.getPage(), param.getPageSize()),
                new LambdaQueryWrapper<DeviceFirmwareEntity>()
                        .eq(DeviceFirmwareEntity::getWorkspaceId, workspaceId)
                        .eq(Objects.nonNull(param.getStatus()), DeviceFirmwareEntity::getStatus, param.getStatus())
                        .like(StringUtils.hasText(param.getProductVersion()), DeviceFirmwareEntity::getFirmwareVersion, param.getProductVersion())
                        .orderByDesc(DeviceFirmwareEntity::getReleaseDate), param.getDeviceName());

        List<DeviceFirmwareDTO> data = page.getRecords().stream().map(this::entity2Dto).collect(Collectors.toList());
        return new PaginationData<DeviceFirmwareDTO>(data, new Pagination(page.getCurrent(), page.getSize(), page.getTotal()));
    }

    /**
     * 导入固件文件用于设备升级。
     *
     * @param workspaceId 工作空间ID，用于标识文件上传的上下文环境。
     * @param creator 文件上传者的用户名，用于记录操作者信息。
     * @param param 固件上传参数，包含发布说明、状态等信息。
     * @param file 上传的固件文件，类型为MultipartFile。
     */
    @Override
    public void importFirmwareFile(String workspaceId, String creator, DeviceFirmwareUploadParam param, MultipartFile file) {
        // 构造Redis键值，用于标记文件上传状态
        String key = RedisConst.FILE_UPLOADING_PREFIX + workspaceId;
        String existKey = key + file.getOriginalFilename();

        // 检查文件是否正在上传，若存在则抛出异常
        if (djiRedisService.getExpire(existKey) > 0) {
            throw new RuntimeException("Please try again later.");
        }

        // 设置文件上传标记，防止重复上传
        djiRedisService.setWithExpire(existKey, true, RedisConst.DEVICE_ALIVE_SECOND);

        try (InputStream is = file.getInputStream()) {
            // 获取文件大小并计算MD5值
            long size = is.available();
            String md5 = DigestUtils.md5DigestAsHex(is);
            key += md5;

            // 检查文件是否已存在，若存在则抛出异常
            boolean exist = checkFileExist(workspaceId, md5);
            if (exist) {
                throw new RuntimeException("The file already exists.");
            }

            // 在Redis中记录文件上传时间戳
            djiRedisService.set(key, System.currentTimeMillis());

            // 验证固件文件格式是否正确
            Optional<DeviceFirmwareDTO> firmwareOpt = verifyFirmwareFile(file);
            if (firmwareOpt.isEmpty()) {
                throw new RuntimeException("The file format is incorrect.");
            }

            // 生成固件ID和对象存储路径
            String firmwareId = UUID.randomUUID().toString();
            String objectKey = OssConfiguration.objectDirPrefix + File.separator + firmwareId + FirmwareFileProperties.FIRMWARE_FILE_SUFFIX;

            // 将文件上传至对象存储服务（OSS）
            ossServiceContext.putObject(OssConfiguration.bucket, objectKey, file.getInputStream());
            log.info("upload success. {}", file.getOriginalFilename());

            // 构造固件信息对象并保存
            DeviceFirmwareDTO firmware = DeviceFirmwareDTO.builder()
                    .releaseNote(param.getReleaseNote())
                    .firmwareStatus(param.getStatus())
                    .fileMd5(md5)
                    .objectKey(objectKey)
                    .fileName(file.getOriginalFilename())
                    .workspaceId(workspaceId)
                    .username(creator)
                    .fileSize(size)
                    .productVersion(firmwareOpt.get().getProductVersion())
                    .releasedTime(firmwareOpt.get().getReleasedTime())
                    .firmwareId(firmwareId)
                    .build();

            saveFirmwareInfo(firmware, param.getDeviceName());
        } catch (IOException e) {
            // 捕获并打印IO异常
            log.error("An error occurred while processing the file: {}", e.getMessage(), e);
        } finally {
            // 清理Redis中的文件上传标记
            djiRedisService.del(key);
        }
    }

    /**
     * 保存固件信息及其关联的设备名称。
     *
     * @param firmware    包含固件信息的DTO对象，将被转换为实体并存储到数据库中。
     * @param deviceNames 与该固件相关联的设备名称列表，用于进一步保存固件与设备的映射关系。
     */
    @Override
    public void saveFirmwareInfo(DeviceFirmwareDTO firmware, List<String> deviceNames) {
        // 将固件DTO对象转换为实体对象
        DeviceFirmwareEntity entity = dto2Entity(firmware);

        // 将实体对象插入到数据库中
        mapper.insert(entity);

        // 保存固件与设备名称的映射关系
        firmwareModelService.saveFirmwareDeviceName(
                FirmwareModelDTO.builder().firmwareId(entity.getFirmwareId()).deviceNames(deviceNames).build());
    }

    /**
     * 更新设备固件信息
     *
     * @param firmware 设备固件DTO对象，包含要更新的固件信息
     */
    @Override
    public void updateFirmwareInfo(DeviceFirmwareDTO firmware) {
        mapper.update(dto2Entity(firmware),
                new LambdaUpdateWrapper<DeviceFirmwareEntity>()
                        .eq(DeviceFirmwareEntity::getFirmwareId, firmware.getFirmwareId()));
    }

    /**
     * 检查设备进行OTA升级的条件是否满足
     *
     * @param dockSn 设备序列号，用于唯一标识一个设备
     * @throws RuntimeException 如果设备不满足升级条件，则抛出运行时异常
     */
    private void checkOtaConditions(String dockSn) {
        // 从Redis中获取设备信息，如果设备信息为空，则说明设备离线
        Optional<OsdDock> deviceOpt = deviceRedisService.getDeviceOsd(dockSn, OsdDock.class);
        if (deviceOpt.isEmpty()) {
            throw new RuntimeException("Dock is offline.");
        }

        // 检查设备的紧急停止状态，如果紧急停止按钮被按下，则不能进行升级
        boolean emergencyStopState = deviceOpt.get().getEmergencyStopState();
        if (emergencyStopState) {
            throw new RuntimeException("The emergency stop button of the dock is pressed and can't be upgraded.");
        }

        // 检查设备当前的模式，只有在空闲模式下才能进行升级
        DockModeCodeEnum dockMode = deviceRedisService.getDeviceOsd(dockSn, OsdDock.class).map(OsdDock::getModeCode).orElse(null);
        if (DockModeCodeEnum.IDLE != dockMode) {
            throw new RuntimeException("The current status of the dock can't be upgraded.");
        }
    }

    /**
     * 解析并验证固件文件信息。
     * @param file 上传的固件文件，类型为 MultipartFile。
     *             该文件应为 ZIP 格式，且包含符合命名规则的配置文件。
     * @return 包含固件信息的 Optional 对象，类型为 DeviceFirmwareDTO。
     *         如果未找到符合条件的配置文件或发生异常，则返回 Optional.empty()。
     */
    private Optional<DeviceFirmwareDTO> verifyFirmwareFile(MultipartFile file) {
        try (ZipInputStream unzipFile = new ZipInputStream(file.getInputStream(), StandardCharsets.UTF_8)) {
            ZipEntry nextEntry = unzipFile.getNextEntry();

            // 遍历 ZIP 文件中的每个条目，寻找符合条件的配置文件
            while (Objects.nonNull(nextEntry)) {
                String configName = nextEntry.getName();

                // 检查文件名是否符合要求：不包含路径分隔符，且以指定的后缀结尾
                if (!configName.contains(File.separator) && configName.endsWith(FirmwareFileProperties.FIRMWARE_CONFIG_FILE_SUFFIX + FirmwareFileProperties.FIRMWARE_SIG_FILE_SUFFIX)) {
                    String[] filenameArr = configName.split(FirmwareFileProperties.FIRMWARE_FILE_DELIMITER);

                    // 提取发布日期并去除多余的字符
                    String date = filenameArr[FirmwareFileProperties.FILENAME_RELEASE_DATE_INDEX];
                    int index = date.indexOf(".");
                    if (index != -1) {
                        date = date.substring(0, index);
                    }

                    // 构建并返回包含固件信息的 DTO 对象
                    return Optional.of(DeviceFirmwareDTO.builder()
                            .releasedTime(LocalDate.parse(
                                    date,
                                    DateTimeFormatter.ofPattern(FirmwareFileProperties.FILENAME_RELEASE_DATE_FORMAT)))
                            // 删除版本号前的 "v" 字符
                            .productVersion(filenameArr[FirmwareFileProperties.FILENAME_VERSION_INDEX].substring(1))
                            .build());
                }
                nextEntry = unzipFile.getNextEntry();
            }

        } catch (IOException e) {
            // 捕获并打印 IO 异常信息
            e.printStackTrace();
        }
        // 如果未找到符合条件的配置文件或发生异常，返回空的 Optional
        return Optional.empty();
    }

    private DeviceFirmwareEntity dto2Entity(DeviceFirmwareDTO dto) {
        if (dto == null) {
            return null;
        }
        return DeviceFirmwareEntity.builder()
                .fileName(dto.getFileName())
                .fileMd5(dto.getFileMd5())
                .fileSize(dto.getFileSize())
                .firmwareId(dto.getFirmwareId())
                .firmwareVersion(dto.getProductVersion())
                .objectKey(dto.getObjectKey())
                .releaseDate(Objects.nonNull(dto.getReleasedTime()) ?
                        dto.getReleasedTime().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() : null)
                .releaseNote(dto.getReleaseNote())
                .status(dto.getFirmwareStatus() ? 1 : 0)
                .workspaceId(dto.getWorkspaceId())
                .username(dto.getUsername())
                .build();
    }

    private DeviceFirmwareNoteDTO entity2NoteDto (DeviceFirmwareEntity entity) {
        if (entity == null) {
            return null;
        }
        return DeviceFirmwareNoteDTO.builder()
                .deviceName(entity.getDeviceName())
                .productVersion(entity.getFirmwareVersion())
                .releasedTime(LocalDate.ofInstant(Instant.ofEpochMilli(entity.getReleaseDate()), ZoneId.systemDefault()))
                .releaseNote(entity.getReleaseNote())
                .build();
    }

    private DeviceFirmwareDTO entity2Dto (DeviceFirmwareEntity entity) {
        if (entity == null) {
            return null;
        }
        return DeviceFirmwareDTO.builder()
                .deviceName(Arrays.asList(entity.getDeviceName().split(",")))
                .fileMd5(entity.getFileMd5())
                .fileSize(entity.getFileSize())
                .objectKey(entity.getObjectKey())
                .firmwareId(entity.getFirmwareId())
                .fileName(entity.getFileName())
                .productVersion(entity.getFirmwareVersion())
                .releasedTime(LocalDate.ofInstant(Instant.ofEpochMilli(entity.getReleaseDate()), ZoneId.systemDefault()))
                .releaseNote(entity.getReleaseNote())
                .firmwareStatus(entity.getStatus() == 1)
                .workspaceId(entity.getWorkspaceId())
                .username(entity.getUsername())
                .build();
    }

    private OtaCreateDevice dto2OtaCreateDto(DeviceFirmwareDTO dto) {
        if (dto == null) {
            return null;
        }
        return new OtaCreateDevice()
                .setFileSize(dto.getFileSize())
                .setFileUrl(ossServiceContext.getObjectUrl(OssConfiguration.bucket, dto.getObjectKey()).toString())
                .setFileName(dto.getFileName())
                .setMd5(dto.getFileMd5())
                .setProductVersion(dto.getProductVersion());
    }
}
