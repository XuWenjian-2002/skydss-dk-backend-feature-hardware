package com.skydss.dataaccess.dji.log.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.2
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogsFileDTO {

    private String fileId;

    private String name;

    private Long size;

    private String logsId;

    private String deviceSn;

    private String fingerprint;

    private String objectKey;

    private Integer status;

}
