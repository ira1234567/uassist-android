package com.assist.server.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "pickup_points")
@Data
public class PickupPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String address;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
}
