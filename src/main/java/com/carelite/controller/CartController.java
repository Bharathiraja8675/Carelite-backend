package com.carelite.controller;

import com.carelite.entity.Cart;
import com.carelite.entity.MenuItem;
import com.carelite.entity.User;
import com.carelite.repository.CartRepository;
import com.carelite.repository.MenuItemRepository;
import com.carelite.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartRepository cartRepo;
    private final UserRepository userRepo;
    private final MenuItemRepository menuItemRepo;

    @GetMapping
    public ResponseEntity<?> getCart(@AuthenticationPrincipal UserDetails ud){
        if (ud==null) return ResponseEntity.status(401).build();
        var userOpt = userRepo.findByPhone(ud.getUsername());
        if (userOpt.isEmpty()) return ResponseEntity.status(404).build();
        var cartOpt = cartRepo.findByUserId(userOpt.get().getId());
        return cartOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.ok().body(Map.of("message","empty")));
    }

    @PostMapping
    public ResponseEntity<?> upsertCart(@AuthenticationPrincipal UserDetails ud, @RequestBody Cart incoming){
        if (ud==null) return ResponseEntity.status(401).build();
        var user = userRepo.findByPhone(ud.getUsername()).orElseThrow();
        Optional<Cart> cOpt = cartRepo.findByUserId(user.getId());
        Cart cart = cOpt.orElseGet(() -> Cart.builder().user(user).restaurant(incoming.getRestaurant()).build());
        cart.setItems(incoming.getItems());
        cartRepo.save(cart);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping
    public ResponseEntity<?> clearCart(@AuthenticationPrincipal UserDetails ud){
        var user = userRepo.findByPhone(ud.getUsername()).orElse(null);
        if (user==null) return ResponseEntity.status(401).build();
        cartRepo.findByUserId(user.getId()).ifPresent(cartRepo::delete);
        return ResponseEntity.noContent().build();
    }
}
