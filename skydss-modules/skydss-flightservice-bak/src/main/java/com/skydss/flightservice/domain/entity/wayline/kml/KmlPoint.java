package com.skydss.flightservice.domain.entity.wayline.kml;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

@Data
@XStreamAlias("Point")
public class KmlPoint {

    @XStreamAlias("coordinates")
    private String coordinates;

}
