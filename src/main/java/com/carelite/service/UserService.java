package com.carelite.service;

import java.util.Optional;

import com.carelite.entity.User;

public interface UserService {

    User save(User user);

    Optional<User> findByPhone(String phone);
}