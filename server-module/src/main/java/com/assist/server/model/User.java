package com.assist.server.model;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String firebaseUid;
    private String email;
    private String name;
    private String phone;
    private String vpoNumber;
    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
}
