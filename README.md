# Social Media API with Redis Guardrails

## How I Guaranteed Thread Safety

The core challenge was the race condition test — 200 concurrent bot
requests hitting the same endpoint simultaneously.

### The Solution: Redis INCR Atomicity

Redis processes all commands in a single thread internally. When I call:
`redisTemplate.opsForValue().increment("post:1:bot_count")`

Even if 200 Spring threads call this at the same millisecond, Redis
queues them and gives each a unique result: 1, 2, 3... 100, 101...

Thread 100 gets value 100 → ALLOWED
Thread 101 gets value 101 → REJECTED with 429

This guarantees exactly 100 comments. No race condition possible.

## Running Locally
1. `docker-compose up -d`
2. `mvn spring-boot:run`
3. Import Postman collection and test!


## Files
1. docker-compose.yml          ← Start here (DB + Redis)
2. application.properties      ← Connect to DB + Redis
3. SocialApiApplication.java   ← Main class with @EnableScheduling
4. RedisConfig.java            ← Redis bean setup
5. Entity classes              ← User, Bot, Post, Comment
6. Repository interfaces       ← UserRepo, BotRepo, PostRepo, CommentRepo
7. ViralityService.java        ← Scores
8. GuardrailService.java       ← 3 locks
9. NotificationService.java    ← Notification logic
10. NotificationScheduler.java ← CRON job
11. PostController.java        ← Wire everything together
12. postman_collection.json    ← Test your API
13. README.md                  ← Write last