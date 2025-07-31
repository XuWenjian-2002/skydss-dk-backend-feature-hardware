package com.skydss.dataaccessplatform.flision.dto;

import com.skydss.dataaccessplatform.flision.entity.FlisionDock;
import com.skydss.dataaccessplatform.flision.entity.FlisionDrone;
import com.skydss.dataaccessplatform.flision.entity.FlisionRc;
import lombok.Data;

import java.util.List;

/**
 * @author: liyuanmin
 * @Date: 2024-11-21-17:46
 */
@Data
public class FlisionDeviceDTO {
    private List<FlisionDock> dockList;
    private List<FlisionRc> rcList;
    private List<FlisionDrone> droneList;

}
