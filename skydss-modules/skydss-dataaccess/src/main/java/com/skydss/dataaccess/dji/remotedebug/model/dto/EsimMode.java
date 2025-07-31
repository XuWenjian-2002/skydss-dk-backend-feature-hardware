package com.skydss.dataaccess.dji.remotedebug.model.dto;

import com.dji.sdk.cloudapi.debug.DongleDeviceTypeEnum;
import com.dji.sdk.cloudapi.device.SimSlotEnum;
import com.dji.sdk.cloudapi.device.TelecomOperatorEnum;
import com.skydss.dataaccess.dji.control.service.impl.RemoteDebugHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @version 1.3
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EsimMode extends RemoteDebugHandler {

    private String imei;

    private DongleDeviceTypeEnum deviceType;

    private SimSlotEnum simSlot;

    private TelecomOperatorEnum telecomOperator;

}
