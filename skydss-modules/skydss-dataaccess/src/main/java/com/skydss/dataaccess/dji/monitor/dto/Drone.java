package com.skydss.dataaccess.dji.monitor.dto;

import lombok.Data;

import java.util.Date;

@Data
public class Drone {

    private String name;

    private String sn;

    private Date  takeoffTime;

}
