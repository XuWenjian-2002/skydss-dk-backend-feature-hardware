package com.skydss.dataaccess.dji.manage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 0.2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TelemetryDTO<T> {

    private T host;

    private String sn;
}
