package com.assist.server.model.dto.osm;

import lombok.Data;

import java.util.List;

@Data
public class OsmResponse {
    private List<OsmElement> elements;
}
