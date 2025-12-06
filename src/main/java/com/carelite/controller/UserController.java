package com.carelite.controller;

import com.carelite.entity.User;
import com.carelite.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal UserDetails ud){
        if (ud==null) return ResponseEntity.status(401).build();
        var opt = userService.findByPhone(ud.getUsername());
        return opt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(404).body("not found"));
    }

    @PutMapping("/me")
    public ResponseEntity<?> update(@AuthenticationPrincipal UserDetails ud, @RequestBody User u){
        var opt = userService.findByPhone(ud.getUsername());
        if (opt.isEmpty()) return ResponseEntity.status(404).build();
        User existing = opt.get();
        existing.setFullName(u.getFullName());
        existing.setEmail(u.getEmail());
        userService.save(existing);
        return ResponseEntity.ok(existing);
    }
}
