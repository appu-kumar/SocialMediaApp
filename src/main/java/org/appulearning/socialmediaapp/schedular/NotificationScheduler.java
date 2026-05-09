package org.appulearning.socialmediaapp.schedular;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final RedisTemplate<String, String> redisTemplate;

    // Runs every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void sweepPendingNotifications() {
        System.out.println("🔄 CRON Sweeper Running...");

        // Find all pending notification lists
        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");

        if (keys == null || keys.isEmpty()) {
            System.out.println("No pending notifications found.");
            return;
        }

        for (String key : keys) {
            // Get all messages from the list
            List<String> messages = redisTemplate.opsForList()
                    .range(key, 0, -1);

            if (messages != null && !messages.isEmpty()) {
                int count = messages.size();
                String firstMessage = messages.get(0);

                // Log summarized notification
                if (count == 1) {
                    System.out.println("Summarized Push Notification: "
                            + firstMessage);
                } else {
                    System.out.println("Summarized Push Notification: "
                            + firstMessage + " and [" + (count - 1)
                            + "] others interacted with your posts.");
                }

                // Clear the list
                redisTemplate.delete(key);
            }
        }
    }
}
