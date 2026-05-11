package com.assist.server.repo;

import com.assist.server.model.AidOffer;
import com.assist.server.model.dto.AidOfferResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AidOfferRepository extends JpaRepository<AidOffer, Long> {
    @Query("SELECT DISTINCT new com.assist.server.model.dto.AidOfferResponse(" +
            "o.id, o.title, o.description, o.category, o.endDate, a.status) " +
            "FROM AidOffer o " +
            "JOIN o.pickupPoints p " +
            "LEFT JOIN AidApplication a ON o.id = a.offer.id AND a.user.id = :userId " +
            "WHERE o.isActive = true " +
            "AND (o.endDate >= CURRENT_DATE OR o.endDate IS NULL) " +
            "AND p.city.id = :cityId")
    List<AidOfferResponse> getOffersWithUserStatus(@Param("userId") Long userId, @Param("cityId") Long cityId);
}
