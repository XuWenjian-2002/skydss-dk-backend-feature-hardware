package com.skydss.dataaccess.dji.manage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 0.1
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DeviceDictionaryDTO {

    private Integer domain;

    private Integer deviceType;

    private Integer subType;

    private String deviceName;

    private String deviceDesc;
}