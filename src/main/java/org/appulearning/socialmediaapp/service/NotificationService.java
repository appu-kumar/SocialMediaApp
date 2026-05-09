package org.appulearning.socialmediaapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final RedisTemplate<String, String> redisTemplate;

    public void handleBotNotification(Long userId, String message) {
        String cooldownKey = "notif_cooldown:" + userId;
        String pendingListKey = "user:" + userId + ":pending_notifs";

        Boolean isOnCooldown = redisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(isOnCooldown)) {
            // User already got a notification recently
            // Add to pending list (queue it up)
            redisTemplate.opsForList().rightPush(pendingListKey, message);
            System.out.println("Notification queued for user: " + userId);
        } else {
            // First notification - send immediately
            System.out.println("Push Notification Sent to User: " + userId
                    + " | Message: " + message);

            // Set 15-minute cooldown
            redisTemplate.opsForValue()
                    .set(cooldownKey, "active", 15, TimeUnit.MINUTES);
        }
    }
}
