package com.assist.server.repo;

import com.assist.server.model.City;
import com.assist.server.model.Place;
import com.assist.server.model.PlaceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {

    Optional<Place> findByOsmId(Long osmId);

    @Modifying
    @Transactional
    void deleteByCityAndLastSyncedBefore(City city, LocalDateTime time);

    List<Place> findByCityIdAndType(Long city_id, PlaceType type);
}
