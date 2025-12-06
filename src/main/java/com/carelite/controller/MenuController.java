package com.carelite.controller;

import com.carelite.entity.Category;
import com.carelite.entity.MenuItem;
import com.carelite.repository.CategoryRepository;
import com.carelite.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
public class MenuController {
    private final CategoryRepository catRepo;
    private final MenuItemRepository itemRepo;

    @PostMapping("/categories")
    public ResponseEntity<Category> addCategory(@RequestBody Category c){
        return ResponseEntity.status(201).body(catRepo.save(c));
    }

    @GetMapping("/categories/{restaurantId}")
    public ResponseEntity<List<Category>> byRestaurant(@PathVariable Long restaurantId){
        return ResponseEntity.ok(catRepo.findByRestaurantId(restaurantId));
    }

    @PostMapping("/items")
    public ResponseEntity<MenuItem> addItem(@RequestBody MenuItem it){
        return ResponseEntity.status(201).body(itemRepo.save(it));
    }

    @GetMapping("/items/{categoryId}")
    public ResponseEntity<List<MenuItem>> items(@PathVariable Long categoryId){
        return ResponseEntity.ok(itemRepo.findByCategoryId(categoryId));
    }
}

