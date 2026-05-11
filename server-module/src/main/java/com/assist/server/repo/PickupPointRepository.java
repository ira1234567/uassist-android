package com.assist.server.repo;

import com.assist.server.model.PickupPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PickupPointRepository extends JpaRepository<PickupPoint, Long> {
    @Query("SELECT p FROM AidOffer o JOIN o.pickupPoints p WHERE o.id = :offerId AND p.city.id = :cityId")
    List<PickupPoint> findPointsForOfferInCity(
            @Param("offerId") Long offerId,
            @Param("cityId") Long cityId
    );
}
