package com.skydss.flightservice.domain.entity.wayline.kml;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

@Data
@XStreamAlias("wpml:waypointTurnParam")
public class KmlWaypointTurnParam {

    @XStreamAlias("wpml:waypointTurnMode")
    private String waypointTurnMode;

    @XStreamAlias("wpml:waypointTurnDampingDist")
    private String waypointTurnDampingDist;

}
