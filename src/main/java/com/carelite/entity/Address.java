package com.carelite.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String houseNo;
    private String street;
    private String area;
    private String city;
    private String pincode;
    private String landmark;
    private String label; // HOME / WORK / OTHER
    private Boolean isDefault = false;
}
