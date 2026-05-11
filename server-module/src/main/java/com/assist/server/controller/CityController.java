package com.assist.server.controller;

import com.assist.server.model.City;
import com.assist.server.model.dto.FirebaseUserPrincipal;
import com.assist.server.service.CityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;

    @GetMapping("/cities")
    public List<City> getAllCities() {
        return cityService.getAllCities();
    }

    @PostMapping("/user/city")
    public ResponseEntity<?> setUserCity(@RequestParam Long cityId, Authentication authentication) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) authentication.getPrincipal();
        String uid = principal.uid();

        cityService.updateUserCity(uid, cityId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/detect")
    public ResponseEntity<City> detectCity(@RequestParam Double lat, @RequestParam Double lng) {
        return cityService.detect(lat, lng)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}