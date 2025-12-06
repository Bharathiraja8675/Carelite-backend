package com.carelite.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Restaurant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    private String name;
    private String address;
    private String cuisines;
    private Double rating;
    private String openingTime;
    private String closingTime;
    private Boolean isOpen = true;
    private String logoUrl;
    private String bannerUrl;
}