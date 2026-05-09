package org.appulearning.socialmediaapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class GuardrailService {

    private final RedisTemplate<String, String> redisTemplate;

    // =============================================
    // LOCK 1: Max 100 bot replies per post
    // =============================================
    public boolean isBotReplyAllowed(Long postId) {
        String key = "post:" + postId + ":bot_count";

        // INCR is atomic - even 200 threads get unique numbers
        Long count = redisTemplate.opsForValue().increment(key);

        if (count > 100) {
            // Undo the increment since we're rejecting
            redisTemplate.opsForValue().decrement(key);
            return false; // BLOCKED
        }
        return true; // ALLOWED
    }

    // =============================================
    // LOCK 2: Max depth 20 levels
    // =============================================
    public boolean isDepthAllowed(int depthLevel) {
        return depthLevel <= 20;
    }

    // =============================================
    // LOCK 3: Bot cooldown - once per 10 mins per human
    // =============================================
    public boolean isCooldownAllowed(Long botId, Long userId) {
        String key = "cooldown:bot_" + botId + ":human_" + userId;

        // Check if key already exists
        Boolean exists = redisTemplate.hasKey(key);

        if (Boolean.TRUE.equals(exists)) {
            return false; // BLOCKED - still in cooldown
        }

        // Set key with 10 minute expiry
        redisTemplate.opsForValue()
                .set(key, "active", 10, TimeUnit.MINUTES);

        return true; // ALLOWED
    }
}
