package com.skydss.dataaccess.dji.log.service;

import com.dji.sdk.cloudapi.log.FileUploadUpdateRequest;
import com.dji.sdk.cloudapi.log.LogModuleEnum;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.PaginationData;
import com.skydss.dataaccess.dji.log.model.dto.DeviceLogsDTO;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsCreateParam;
import com.skydss.dataaccess.dji.log.model.param.DeviceLogsQueryParam;

import java.net.URL;
import java.util.List;

/**
 * @version 1.2
 */
public interface IDeviceLogsService {

    /**
     * Obtain the device upload log list by paging according to the query parameters.
     * @param deviceSn
     * @param param
     * @return
     */
    PaginationData<DeviceLogsDTO> getUploadedLogs(String deviceSn, DeviceLogsQueryParam param);

    /**
     * 获取设备可以实时上传的日志文件列表。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param deviceSn
     * @param domainList
     * @return
     */
    HttpResultResponse getRealTimeLogs(String deviceSn, List<LogModuleEnum> domainList);

    /**
     * Add device logs.
     *
     * @param bid
     * @param username
     * @param deviceSn
     * @param param
     * @return logs id
     */
    String insertDeviceLogs(String bid, String username, String deviceSn, DeviceLogsCreateParam param);

    /**
     * 向网关发起日志上传请求。
     * @param username
     * @param deviceSn
     * @param param
     * @return
     */
    HttpResultResponse pushFileUpload(String username, String deviceSn, DeviceLogsCreateParam param);

    /**
     * 推送上传状态更新的请求。取消日志文件上传。
     * 适用于DJI Dock、DJI Dock 2、DJI Dock 3
     *
     * @param deviceSn
     * @param param
     * @return
     */
    HttpResultResponse pushUpdateFile(String deviceSn, FileUploadUpdateRequest param);

    /**
     * Delete log records.
     * @param deviceSn
     * @param logsId
     */
    void deleteLogs(String deviceSn, String logsId);

    /**
     * Update status, which is updated when the logs upload succeeds or fails.
     * @param logsId
     * @param value
     */
    void updateLogsStatus(String logsId, Integer value);

    /**
     * Get the file address.
     * @param logsId
     * @param fileId
     * @return
     */
    URL getLogsFileUrl(String logsId, String fileId);
}
