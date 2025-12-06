package com.carelite.controller;

import com.carelite.entity.Restaurant;
import com.carelite.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantRepository repo;

    @GetMapping
    public ResponseEntity<List<Restaurant>> list(){
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> get(@PathVariable Long id){
        return repo.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Restaurant> create(@RequestBody Restaurant r){
        return ResponseEntity.status(201).body(repo.save(r));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> update(@PathVariable Long id, @RequestBody Restaurant r){
        return repo.findById(id).map(existing -> {
            existing.setName(r.getName()); existing.setAddress(r.getAddress()); existing.setCuisines(r.getCuisines());
            existing.setOpeningTime(r.getOpeningTime()); existing.setClosingTime(r.getClosingTime());
            existing.setIsOpen(r.getIsOpen());
            return ResponseEntity.ok(repo.save(existing));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}

