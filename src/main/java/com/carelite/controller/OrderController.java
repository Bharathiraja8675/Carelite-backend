package com.carelite.controller;

import com.carelite.entity.*;
import com.carelite.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderRepository orderRepo;
    private final com.carelite.service.OrderBroadcaster broadcaster;
    private final UserRepository userRepo;
    private final MenuItemRepository menuItemRepo;
    private final AddressRepository addressRepo;

    @PostMapping
    public ResponseEntity<?> placeOrder(@AuthenticationPrincipal UserDetails ud, @RequestBody OrderEntity req){
        if (ud==null) return ResponseEntity.status(401).build();
        var user = userRepo.findByPhone(ud.getUsername()).orElseThrow();
        var addr = addressRepo.findById(req.getAddress().getId()).orElseThrow();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem oi : req.getItems()){
            var mi = menuItemRepo.findById(oi.getMenuItem().getId()).orElseThrow();
            if (!mi.getIsAvailable()) return ResponseEntity.status(409).body(Map.of("message","item out of stock", "item", mi.getName()));
            oi.setPrice(mi.getPrice());
            total = total.add(mi.getPrice().multiply(BigDecimal.valueOf(oi.getQuantity())));
        }
        req.setUser(user);
        req.setAddress(addr);
        req.setTotalAmount(total);
        req.setOrderStatus("PLACED");
        List<OrderItem> items = req.getItems().stream().peek(oi -> oi.setOrder(req)).collect(Collectors.toList());
        req.setItems(items);
        var saved = orderRepo.save(req);
        // broadcast to restaurant topic for real-time dashboards
        try { broadcaster.publishOrderEvent(saved.getRestaurant().getId(), Map.of("event","ORDER_CREATED","orderId", saved.getId(), "status", saved.getOrderStatus())); } catch(Exception e) {}
        return ResponseEntity.status(201).body(Map.of("orderId", saved.getId(), "status", saved.getOrderStatus()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id){
        var opt = orderRepo.findById(id);
        return opt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/my")
    public ResponseEntity<?> myOrders(@AuthenticationPrincipal UserDetails ud){
        var user = userRepo.findByPhone(ud.getUsername()).orElseThrow();
        return ResponseEntity.ok(orderRepo.findByUserId(user.getId()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String,String> body){
        var opt = orderRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        var ord = opt.get();
        ord.setOrderStatus(body.get("status"));
        orderRepo.save(ord);
        return ResponseEntity.ok(Map.of("id",ord.getId(),"status",ord.getOrderStatus()));
    }
}
