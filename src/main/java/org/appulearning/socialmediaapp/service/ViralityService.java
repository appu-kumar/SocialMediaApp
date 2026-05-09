package org.appulearning.socialmediaapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViralityService {

    private final RedisTemplate<String, String> redisTemplate;

    // Call this when a bot replies
    public void addBotReplyScore(Long postId) {
        redisTemplate.opsForValue()
                .increment("post:" + postId + ":virality_score", 1);
    }

    // Call this when a human likes
    public void addHumanLikeScore(Long postId) {
        redisTemplate.opsForValue()
                .increment("post:" + postId + ":virality_score", 20);
    }

    // Call this when a human comments
    public void addHumanCommentScore(Long postId) {
        redisTemplate.opsForValue()
                .increment("post:" + postId + ":virality_score", 50);
    }

    // Get current score
    public String getViralityScore(Long postId) {
        return redisTemplate.opsForValue()
                .get("post:" + postId + ":virality_score");
    }
}
