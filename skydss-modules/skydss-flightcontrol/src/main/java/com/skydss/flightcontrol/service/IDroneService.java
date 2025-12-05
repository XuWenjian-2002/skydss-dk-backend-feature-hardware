package com.skydss.flightcontrol.service;

import com.skydss.flightcontrol.domain.request.DroneRequest;

public interface IDroneService {

    String takeOff(String sn);

    String advise(String sn, String longitude, String latitude, Integer absoluteHeight, Integer relativeHeight);

    String pause(String sn);

    String recover(String sn);

    String returnHome(String sn);

    String returnHomeCancel(String sn);

    String powerFly(String sn);

    String powerLoad(String sn);

    String enterDirection(String sn);

    String exitDirection(String sn);

    String direction(DroneRequest request, String ipAddr);

    String urgentStop(String sn);
}