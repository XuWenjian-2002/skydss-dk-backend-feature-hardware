package com.skydss.flightcontrol.service;

import com.skydss.flightcontrol.domain.vo.*;

import java.util.List;

public interface IShowService {

    DockStateVO getDockInfo(String sn);

    DroneStateVO getDroneInfo(String sn);

    DroneLocationVO getDroneLocation(String sn);

    String getDroneStatus(String sn);

    List<String> getOnlineDevices();

    List<VideoUrlVO> getVideoUrl(String sn);
}