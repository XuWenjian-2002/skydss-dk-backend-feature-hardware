package com.skydss.debugdemo.yukong;

import lombok.Data;

@Data
public class BoxListItem {
    private String boxSn;
    private String boxName;
    private String boxVersion;
    private String startTime;
    private int onLine;
    private String videoServer;
    private int videoPort;
    private int lastTaskId;
}
