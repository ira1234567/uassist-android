package com.assist.server.service;

import com.assist.server.model.City;
import com.assist.server.model.User;
import com.assist.server.repo.CityRepository;
import com.assist.server.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;
    private final UserRepository userRepository;

    public List<City> getAllCities() {
        return cityRepository.findAll();
    }

    @Transactional
    public void updateUserCity(String uid, Long cityId) {
        User user = userRepository.findByFirebaseUid(uid)
                .orElseThrow(() -> new RuntimeException("User not found: " + uid));

        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new RuntimeException("City not found: " + cityId));
        user.setCity(city);
        userRepository.save(user);
    }
    
    public Optional<City> detect(Double lat, Double lng){
        return cityRepository.findNearestCity(lat, lng);
    }
}
