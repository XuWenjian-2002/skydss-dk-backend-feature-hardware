package com.skydss.dataaccess.dji.firmware.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * @version 1.2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceFirmwareNoteDTO {

    private String deviceName;

    private String productVersion;

    private String releaseNote;

    private LocalDate releasedTime;
}
