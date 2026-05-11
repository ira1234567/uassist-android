package com.assist.server.repo;

import com.assist.server.model.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {

    @Query(value = "SELECT * FROM cities ORDER BY (ABS(lat - :lat) + ABS(lng - :lng)) ASC LIMIT 1", nativeQuery = true)
    Optional<City> findNearestCity(Double lat, Double lng);
}
