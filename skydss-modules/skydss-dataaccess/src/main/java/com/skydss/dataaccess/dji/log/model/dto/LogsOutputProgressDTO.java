package com.skydss.dataaccess.dji.log.model.dto;

import com.dji.sdk.cloudapi.log.FileUploadStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @version 1.2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogsOutputProgressDTO {

    private String logsId;

    private FileUploadStatusEnum status;

    private List<LogsProgressDTO> files;
}
