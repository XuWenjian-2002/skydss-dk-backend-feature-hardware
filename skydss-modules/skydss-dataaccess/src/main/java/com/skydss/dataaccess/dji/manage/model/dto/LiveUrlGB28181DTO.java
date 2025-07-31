package com.skydss.dataaccess.dji.manage.model.dto;

import lombok.Data;

/**
 * @version 0.1
 */
@Data
public class LiveUrlGB28181DTO {

    private String serverIP;

    private Integer serverPort;

    private String serverID;

    private String agentID;

    private String agentPassword;

    private Integer localPort;

    private String channel;

}