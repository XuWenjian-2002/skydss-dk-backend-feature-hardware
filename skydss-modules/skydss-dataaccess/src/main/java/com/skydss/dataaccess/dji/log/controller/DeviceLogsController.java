package com.skydss.dataaccess.dji.log.controller;

import com.dji.sdk.cloudapi.log.FileUploadUpdateRequest;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.PaginationData;
import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.dataaccess.dji.log.model.dto.DeviceLogsDTO;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsCreateParam;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsGetParam;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsQueryParam;
import com.skydss.dataaccess.dji.log.service.IDeviceLogsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.URL;

/**
 * 远程日志
 * @version 1.2
 */
@RestController
@Slf4j
@RequestMapping("remoteLog")
public class DeviceLogsController {

    @Autowired
    private IDeviceLogsService deviceLogsService;

    /**
     * Obtain the device upload log list by paging according to the query parameters.
     * @param workspaceId
     * @param deviceSn
     * @param param
     * @return
     */
    @GetMapping("/{workspace_id}/devices/{device_sn}/logs-uploaded")
    public HttpResultResponse getUploadedLogs(DeviceLogsQueryParam param, @PathVariable("workspace_id") String workspaceId, @PathVariable("device_sn") String deviceSn) {
        PaginationData<DeviceLogsDTO> data = deviceLogsService.getUploadedLogs(deviceSn, param);
        return HttpResultResponse.success(data);
    }

    /**
     * 获取设备可以实时上传的文件列表。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param deviceSn
     * @param param
     * @return
     */
    @GetMapping("/devices/{device_sn}/getLogsBySn")
    public HttpResultResponse getLogsBySn(@PathVariable("device_sn") String deviceSn, DeviceLogsGetParam param) {
        return deviceLogsService.getRealTimeLogs(deviceSn, param.getDomainList());
    }

    /**
     * 向网关发起日志上传请求。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     * @return
     */
    @PostMapping("/devices/{device_sn}/uploadLogs")
    public HttpResultResponse uploadLogs(@PathVariable("device_sn") String deviceSn, @RequestBody DeviceLogsCreateParam param) {

        String username = SecurityUtils.getUsername();

        return deviceLogsService.pushFileUpload(username,deviceSn, param);
    }

    /**
     * 取消日志文件上传。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     */
    @DeleteMapping("/devices/{device_sn}/cancelUploadLogs")
    public HttpResultResponse cancelUploadedLogs(@PathVariable("device_sn") String deviceSn, @RequestBody FileUploadUpdateRequest param) {

        return deviceLogsService.pushUpdateFile(deviceSn, param);
    }

    /**
     * 删除上传历史记录。
     * @return
     */
    @DeleteMapping("/{workspace_id}/devices/{device_sn}/logs/{logs_id}")
    public HttpResultResponse deleteUploadedLogs(@PathVariable("workspace_id") String workspaceId,
                                                 @PathVariable("device_sn") String deviceSn,
                                                 @PathVariable("logs_id") String logsId) {
        deviceLogsService.deleteLogs(deviceSn, logsId);
        return HttpResultResponse.success();
    }
    /**
     * Query the download address of the file according to the wayline file id,
     * and redirect to this address directly for download.
     * @param workspaceId
     * @param fileId
     * @param logsId
     * @param response
     */
    @GetMapping("/{workspace_id}/logs/{logs_id}/url/{file_id}")
    public HttpResultResponse getFileUrl(@PathVariable(name = "workspace_id") String workspaceId,
                                         @PathVariable(name = "file_id") String fileId,
                                         @PathVariable(name = "logs_id") String logsId, HttpServletResponse response) {

        try {
            URL url = deviceLogsService.getLogsFileUrl(logsId, fileId);
            return HttpResultResponse.success(url.toString());
        } catch (Exception e) {
            log.error("Failed to get the logs file download address.");
            e.printStackTrace();
        }
        return HttpResultResponse.error("Failed to get the logs file download address.");
    }
}
