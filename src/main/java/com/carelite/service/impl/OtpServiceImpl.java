package com.carelite.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.carelite.service.OtpService;

@Service
public class OtpServiceImpl implements OtpService {

    private final Map<String, String> otpStore = new HashMap<>();
    private final Random random = new Random();

    @Override
    public void sendOtp(String phone) {
        String otp = String.valueOf(100000 + random.nextInt(900000));
        otpStore.put(phone, otp);
        System.out.println("OTP for " + phone + " : " + otp);
    }

    @Override
    public boolean verifyOtp(String phone, String otp) {
        return otp.equals(otpStore.get(phone));
    }
}
