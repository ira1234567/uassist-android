package com.assist.server.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "aid_applications", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "offer_id"})
})
@Data
public class AidApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne @JoinColumn(name = "offer_id")
    private AidOffer offer;

    @ManyToOne @JoinColumn(name = "pickup_point_id")
    private PickupPoint selectedPoint;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    private String adminComment;
    private LocalDateTime updatedAt = LocalDateTime.now();
}
