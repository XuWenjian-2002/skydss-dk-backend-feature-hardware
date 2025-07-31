package com.skydss.dataaccess.dji.firmware.service;

import com.skydss.dataaccess.dji.firmware.model.dto.FirmwareModelDTO;

/**
 * @version 1.3
 */
public interface IFirmwareModelService {

    /**
     * Save the relationship between firmware files and device models.
     * @param firmwareModel
     */
    void saveFirmwareDeviceName(FirmwareModelDTO firmwareModel);

}
