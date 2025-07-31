package com.skydss.dataaccess.dji.firmware.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @version 1.3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirmwareModelDTO {

    private String firmwareId;

    private List<String> deviceNames;
}
