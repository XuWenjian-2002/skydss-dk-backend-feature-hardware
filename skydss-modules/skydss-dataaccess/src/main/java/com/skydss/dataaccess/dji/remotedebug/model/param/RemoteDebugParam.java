package com.skydss.dataaccess.dji.remotedebug.model.param;

import lombok.Data;

/**
 * @author sean
 * @version 1.3
 * @date 2022/11/14
 */
@Data
public class RemoteDebugParam {

    private Integer action;

    private String imei;

    private String deviceType;

    private String simSlot;

    private String telecomOperator;

}
