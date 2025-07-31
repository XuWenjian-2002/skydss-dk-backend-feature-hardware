package com.skydss.dataaccess.dji.log.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogsProgressDTO {

    private String deviceSn;

    private String deviceModelDomain;

    private Integer progress;

    private Integer result;

    private Float uploadRate;

    private String status;

}
