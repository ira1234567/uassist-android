package com.assist.server.controller;

import com.assist.server.model.AidApplication;
import com.assist.server.model.PickupPoint;
import com.assist.server.model.dto.AidApplicationResponse;
import com.assist.server.model.dto.AidApplyRequest;
import com.assist.server.model.dto.AidOfferResponse;
import com.assist.server.model.dto.FirebaseUserPrincipal;
import com.assist.server.repo.AidApplicationRepository;
import com.assist.server.service.AidService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aid")
@RequiredArgsConstructor
public class AidController {

    private final AidService aidService;
    private final AidApplicationRepository applicationRepository;

    @GetMapping("/offers")
    public List<AidOfferResponse> getOffers(Authentication auth) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) auth.getPrincipal();
        return aidService.getOffersForUser(principal.uid());
    }

    @GetMapping("/points")
    public List<PickupPoint> getPoints(@RequestParam Long offerId, Authentication auth) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) auth.getPrincipal();
        return aidService.getPointsForOffer(offerId, principal.uid());
    }

    @PostMapping("/apply")
    public ResponseEntity<?> apply(@RequestBody AidApplyRequest request, Authentication auth) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) auth.getPrincipal();
        aidService.applyForAid(principal.uid(), request.getOfferId(), request.getPickupPointId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-applications")
    public List<AidApplicationResponse> getMyApplications(Authentication auth) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) auth.getPrincipal();
        List<AidApplication> apps = applicationRepository.findByUserFirebaseUidOrderByUpdatedAtDesc(principal.uid());

        return apps.stream().map(app -> new AidApplicationResponse(
                app.getId(),
                app.getOffer().getTitle(),
                app.getStatus(),
                app.getAdminComment(),
                app.getUpdatedAt()
        )).toList();
    }
}
