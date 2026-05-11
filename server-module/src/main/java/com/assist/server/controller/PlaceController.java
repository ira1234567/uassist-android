package com.assist.server.controller;

import com.assist.server.model.Place;
import com.assist.server.model.PlaceType;
import com.assist.server.repo.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
public class PlaceController {

    private final PlaceRepository placeRepository;

    @GetMapping
    public ResponseEntity<List<Place>> getPlaces(
            @RequestParam Long cityId,
            @RequestParam PlaceType type) {

        List<Place> places = placeRepository.findByCityIdAndType(cityId, type);
        return ResponseEntity.ok(places);
    }
}
