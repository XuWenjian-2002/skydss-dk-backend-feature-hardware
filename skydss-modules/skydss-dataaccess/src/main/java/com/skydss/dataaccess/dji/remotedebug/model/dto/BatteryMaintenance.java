package com.skydss.dataaccess.dji.remotedebug.model.dto;

import com.dji.sdk.cloudapi.device.BatteryMaintenanceEnum;
import com.skydss.dataaccess.dji.control.service.impl.RemoteDebugHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author yuejh
 * @version 1.3
 * @date 2025/3/13
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatteryMaintenance  extends RemoteDebugHandler {

    private BatteryMaintenanceEnum action;

}
