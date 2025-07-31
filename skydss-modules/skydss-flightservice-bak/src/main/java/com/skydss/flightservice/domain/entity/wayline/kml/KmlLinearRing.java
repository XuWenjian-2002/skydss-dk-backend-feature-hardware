package com.skydss.flightservice.domain.entity.wayline.kml;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

@Data
@XStreamAlias("LinearRing")
public class KmlLinearRing {

    @XStreamAlias("coordinates")
    private String coordinates;

}
