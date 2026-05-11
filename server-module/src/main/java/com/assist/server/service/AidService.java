package com.assist.server.service;

import com.assist.server.model.*;
import com.assist.server.model.dto.AidOfferResponse;
import com.assist.server.repo.AidApplicationRepository;
import com.assist.server.repo.AidOfferRepository;
import com.assist.server.repo.PickupPointRepository;
import com.assist.server.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AidService {

    private final AidOfferRepository offerRepository;
    private final AidApplicationRepository applicationRepository;
    private final PickupPointRepository pickupPointRepository;
    private final UserRepository userRepository;

    public List<AidOfferResponse> getOffersForUser(String firebaseUid) {
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new RuntimeException("Юзера не знайдено"));

        Long cityId = (user.getCity() != null) ? user.getCity().getId() : null;

        return offerRepository.getOffersWithUserStatus(user.getId(), cityId);
    }


    public List<PickupPoint> getPointsForOffer(Long offerId, String firebaseUid) {
        User user = userRepository.findByFirebaseUid(firebaseUid).orElseThrow();
        if (user.getCity() == null) return List.of();

        return pickupPointRepository.findPointsForOfferInCity(offerId, user.getCity().getId());
    }

    @Transactional
    public void applyForAid(String firebaseUid, Long offerId, Long pointId) {
        User user = userRepository.findByFirebaseUid(firebaseUid).orElseThrow();

        if (applicationRepository.existsByUserIdAndOfferId(user.getId(), offerId)) {
            throw new RuntimeException("Ви вже подали заявку на цю програму");
        }

        AidOffer offer = offerRepository.findById(offerId).orElseThrow();
        PickupPoint point = pickupPointRepository.findById(pointId).orElseThrow();

        AidApplication application = new AidApplication();
        //user name, number not null
        application.setUser(user);
        application.setOffer(offer);
        application.setSelectedPoint(point);
        application.setStatus(ApplicationStatus.PENDING);

        applicationRepository.save(application);
    }
    @Transactional
    public void updateApplicationStatus(Long appId, ApplicationStatus newStatus, String comment) {
        AidApplication app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Заявку не знайдено"));

        if (newStatus == ApplicationStatus.PENDING) {
            throw new RuntimeException("Не можна змінити статус назад на 'В очікуванні'");
        }
        if (comment == null || comment.trim().isEmpty()) {
            throw new RuntimeException("Коментар (інструкція для користувача) є обов'язковим");
        }
        app.setStatus(newStatus);
        app.setAdminComment(comment);
        app.setUpdatedAt(LocalDateTime.now());

        applicationRepository.save(app);
    }
}
