package org.appulearning.socialmediaapp.controller;
import org.appulearning.socialmediaapp.entity.Bot;
import org.appulearning.socialmediaapp.repository.BotRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import lombok.RequiredArgsConstructor;
import java.util.Map;

@RestController
@RequestMapping("/api/bots")
@RequiredArgsConstructor
public class BotController {

    private final BotRepository botRepository;

    // Create Bot
    @PostMapping
    public ResponseEntity<?> createBot(@RequestBody Map<String, Object> body) {
        String name = body.get("name").toString();
        String persona = body.get("personaDescription").toString();

        Bot bot = new Bot();
        bot.setName(name);
        bot.setPersonaDescription(persona);

        botRepository.save(bot);
        return ResponseEntity.ok(bot);
    }

    // Get All Bots
    @GetMapping
    public ResponseEntity<?> getAllBots() {
        return ResponseEntity.ok(botRepository.findAll());
    }

    // Get Bot by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getBotById(@PathVariable Long id) {
        return ResponseEntity.ok(
                botRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Bot not found"))
        );
    }
}
