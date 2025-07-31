package com.skydss.dataaccess.dji.firmware.controller;

import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.PaginationData;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.dataaccess.dji.firmware.model.dto.DeviceFirmwareDTO;
import com.skydss.dataaccess.dji.firmware.model.dto.DeviceFirmwareNoteDTO;
import com.skydss.dataaccess.dji.firmware.model.dto.DeviceFirmwareUpgradeDTO;
import com.skydss.dataaccess.dji.firmware.model.dto.FirmwareFileProperties;
import com.skydss.dataaccess.dji.firmware.model.param.DeviceFirmwareQueryParam;
import com.skydss.dataaccess.dji.firmware.model.param.DeviceFirmwareUpdateParam;
import com.skydss.dataaccess.dji.firmware.model.param.DeviceFirmwareUploadParam;
import com.skydss.dataaccess.dji.firmware.service.IDeviceFirmwareService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 固件升级
 * @version 1.2
 */
@RestController
@RequestMapping("/firmwares")
@Validated
public class DeviceFirmwareController {

    @Autowired
    private IDeviceFirmwareService service;

    /**
     * 获取此设备型号的最新固件版本信息。
     * @param deviceNames
     * @return
     */
    @GetMapping("/firmware-release-notes/latest")
    public HttpResultResponse<List<DeviceFirmwareNoteDTO>> getLatestFirmwareNote(@RequestParam("device_name") List<String> deviceNames) {

        List<DeviceFirmwareNoteDTO> releaseNotes = deviceNames.stream()
                .map(deviceName -> service.getLatestFirmwareReleaseNote(deviceName))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        return HttpResultResponse.success(releaseNotes);
    }

    /**
     * 根据参数查询固件信息。
     * @param workspaceId
     * @param param
     * @return
     */
    @GetMapping("/{workspace_id}/firmwares")
    public HttpResultResponse<PaginationData<DeviceFirmwareDTO>> getAllFirmwarePagination(
            @PathVariable("workspace_id") String workspaceId, @Valid DeviceFirmwareQueryParam param) {

        PaginationData<DeviceFirmwareDTO> data = service.getAllFirmwarePagination(workspaceId, param);
        return HttpResultResponse.success(data);
    }

    /**
     * 导入固件文件用于设备升级。
     *
     * @param request
     * @param workspaceId
     * @param file 固件文件，必须为非空，支持通过MultipartFile上传。
     *             如果未接收到文件，将抛出参数校验异常。
     * @param param 设备固件上传的参数，包含与固件相关的元信息，需符合校验规则。
     * @return
     */
    @PostMapping("/{workspace_id}/file/upload")
    public HttpResultResponse importFirmwareFile(HttpServletRequest request, @PathVariable("workspace_id") String workspaceId,
                                                 @NotNull(message = "No file received.") MultipartFile file,
                                                 @Valid DeviceFirmwareUploadParam param) {

        // 检查文件格式是否正确，仅允许特定后缀的固件文件
        if (!file.getOriginalFilename().endsWith(FirmwareFileProperties.FIRMWARE_FILE_SUFFIX)) {
            return HttpResultResponse.error("The file format is incorrect.");
        }

        // 从请求中提取用户身份信息，用于记录操作者
        String creator = SecurityUtils.getUsername();

        // 调用服务层方法完成固件文件的导入操作
        service.importFirmwareFile(workspaceId, creator, param, file);
        return HttpResultResponse.success();
    }

    /**
     * 修改固件可用性状态。
     * @param workspaceId
     * @param firmwareId
     * @param param
     * @return
     */
    @PutMapping("/{workspace_id}/firmwares/{firmware_id}")
    public HttpResultResponse changeFirmwareStatus(@PathVariable("workspace_id") String workspaceId,
                                                   @PathVariable("firmware_id") String firmwareId,
                                                   @Valid @RequestBody DeviceFirmwareUpdateParam param) {

        service.updateFirmwareInfo(DeviceFirmwareDTO.builder()
                .firmwareId(firmwareId).firmwareStatus(param.getStatus()).build());
        return HttpResultResponse.success();
    }

    /**
     * 提供离线固件升级任务。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     * @param workspaceId
     * @param upgradeDTOS
     * @return
     */
    @PostMapping("/{workspace_id}/devices/ota")
    public HttpResultResponse createOtaJob(@PathVariable("workspace_id") String workspaceId,
                                           @RequestBody List<DeviceFirmwareUpgradeDTO> upgradeDTOS) {
        return service.createDeviceOtaJob(workspaceId, upgradeDTOS);
    }

}
