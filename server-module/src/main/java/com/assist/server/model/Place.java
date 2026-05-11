package com.assist.server.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "places")
@Data
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long osmId;

    private String name;
    private String address;
    private Double lat;
    private Double lng;
    @Enumerated(EnumType.STRING)
    private PlaceType type;

    private LocalDateTime lastSynced;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
}
