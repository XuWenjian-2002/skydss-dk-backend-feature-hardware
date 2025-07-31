package com.skydss.dataaccess.dji.log.model.dto;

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
@AllArgsConstructor
@NoArgsConstructor
public class LogsFileUploadListDTO {

    private List<LogsFileUploadDTO> files;

    private Integer result;
}
