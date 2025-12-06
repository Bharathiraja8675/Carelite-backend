package com.carelite.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String ingredients;
    private BigDecimal price;
    private String imageUrl;
    private String type; // VEG / NON_VEG
    private String tags;
    private Boolean isAvailable = true;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
