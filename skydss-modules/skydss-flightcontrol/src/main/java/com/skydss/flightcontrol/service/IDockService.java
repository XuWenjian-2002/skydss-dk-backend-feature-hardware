package com.skydss.flightcontrol.service;

public interface IDockService {

    String taskStart(String sn);

    String open(String sn);

    String close(String sn);

    String reset(String sn);

    String droneOpen(String sn);

    String droneClose(String sn);

    String chargeOpen(String sn);

    String chargeClose(String sn);

    String debugOpen(String sn);

    String debugClose(String sn);

    String lightOpen(String sn);

    String lightClose(String sn);

    String alarmOpen(String sn);

    String alarmClose(String sn);

    String airColdOpen(String sn);

    String airHotOpen(String sn);

    String airClose(String sn);

    String returnHome(String sn);
}