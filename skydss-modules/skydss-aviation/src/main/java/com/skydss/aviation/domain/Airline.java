package com.skydss.aviation.domain;

import lombok.Data;

import java.util.List;

@Data
public class Airline {

    private String name;

    private Integer groundHeight;

    private String heightMode;

    private List<AirlinePoint> points;
}
