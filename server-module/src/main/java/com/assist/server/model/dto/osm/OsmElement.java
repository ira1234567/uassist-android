package com.assist.server.model.dto.osm;

import lombok.Data;

import java.util.Map;

@Data
public class OsmElement {
    private long id;
    private Double lat;
    private Double lon;
    private OsmCenter center;
    private Map<String, String> tags;


    public double getActualLat() {
        return center != null ? center.getLat() : (lat != null ? lat : 0.0);
    }
    public double getActualLon() {
        return center != null ? center.getLon() : (lon != null ? lon : 0.0);
    }
}


