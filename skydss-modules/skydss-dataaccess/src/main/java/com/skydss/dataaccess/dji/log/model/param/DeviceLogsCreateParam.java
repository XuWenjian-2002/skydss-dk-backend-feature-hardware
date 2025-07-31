package com.skydss.dataaccess.dji.log.model.param;

import com.dji.sdk.cloudapi.log.FileUploadStartFile;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * @version 1.2
 */
@Data
public class DeviceLogsCreateParam {

    @JsonProperty("logs_information")
    private String logsInformation;

//    private Long happenTime;

    @JsonProperty("files")
    private List<FileUploadStartFile> files;
}
