package com.carelite.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderBroadcaster {
    private final SimpMessagingTemplate template;

    // publish to restaurant topic
    public void publishOrderEvent(Long restaurantId, Map<String, Object> payload) {
        template.convertAndSend("/topic/restaurant." + restaurantId + ".orders", payload);
    }
}
