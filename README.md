social-api/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── socialapi/
│       │           │
│       │           ├── SocialApiApplication.java          ← Main class
│       │           │
│       │           ├── config/
│       │           │   └── RedisConfig.java               ← Redis setup
│       │           │
│       │           ├── entity/
│       │           │   ├── User.java                      ← User table
│       │           │   ├── Bot.java                       ← Bot table
│       │           │   ├── Post.java                      ← Post table
│       │           │   └── Comment.java                   ← Comment table
│       │           │
│       │           ├── repository/
│       │           │   ├── UserRepository.java
│       │           │   ├── BotRepository.java
│       │           │   ├── PostRepository.java
│       │           │   └── CommentRepository.java
│       │           │
│       │           ├── service/
│       │           │   ├── ViralityService.java           ← Scores in Redis
│       │           │   ├── GuardrailService.java          ← 3 locks in Redis
│       │           │   └── NotificationService.java       ← Notification logic
│       │           │
│       │           ├── scheduler/
│       │           │   └── NotificationScheduler.java     ← CRON sweeper
│       │           │
│       │           └── controller/
│       │               └── PostController.java            ← REST endpoints
│       │
│       └── resources/
│           └── application.properties                     ← DB + Redis config
│
├── docker-compose.yml                                     ← Postgres + Redis
├── postman_collection.json                                ← API testing
└── README.md                                              ← Explanation