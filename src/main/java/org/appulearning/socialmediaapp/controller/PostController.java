package org.appulearning.socialmediaapp.controller;

import lombok.RequiredArgsConstructor;
import org.appulearning.socialmediaapp.entity.Bot;
import org.appulearning.socialmediaapp.entity.Comment;
import org.appulearning.socialmediaapp.entity.Post;
import org.appulearning.socialmediaapp.entity.User;
import org.appulearning.socialmediaapp.repository.BotRepository;
import org.appulearning.socialmediaapp.repository.CommentRepository;
import org.appulearning.socialmediaapp.repository.PostRepository;
import org.appulearning.socialmediaapp.repository.UserRepository;
import org.appulearning.socialmediaapp.service.GuardrailService;
import org.appulearning.socialmediaapp.service.NotificationService;
import org.appulearning.socialmediaapp.service.ViralityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final GuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;
    private final BotRepository botRepository;

    // =============================================
    // CREATE POST
    // =============================================
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String content = body.get("content").toString();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = new Post();
        post.setAuthor(user);
        post.setContent(content);
        postRepository.save(post);

        return ResponseEntity.ok(post);
    }

    // =============================================
    // ADD COMMENT (with all guardrails)
    // =============================================
    @PostMapping("/{postId}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable Long postId,
            @RequestBody Map<String, Object> body) {

        Long botId = body.get("botId") != null
                ? Long.valueOf(body.get("botId").toString()) : null;
        Long userId = body.get("userId") != null
                ? Long.valueOf(body.get("userId").toString()) : null;
        String content = body.get("content").toString();
        int depthLevel = Integer.parseInt(body.get("depthLevel").toString());

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // === GUARDRAIL CHECK FOR BOT COMMENTS ===
        if (botId != null) {

            // Check 1: Depth cap
            if (!guardrailService.isDepthAllowed(depthLevel)) {
                return ResponseEntity.status(429)
                        .body("❌ Rejected: Comment thread too deep (max 20 levels)");
            }

            // Check 2: Horizontal cap (max 100 bot replies)
            if (!guardrailService.isBotReplyAllowed(postId)) {
                return ResponseEntity.status(429)
                        .body("❌ Rejected: Post has reached max 100 bot replies");
            }

            // Check 3: Cooldown cap
            Long postOwnerId = post.getAuthor().getId();
            if (!guardrailService.isCooldownAllowed(botId, postOwnerId)) {
                return ResponseEntity.status(429)
                        .body("❌ Rejected: Bot is on cooldown for this user");
            }

            // All checks passed - save the comment
            Comment comment = new Comment();
            comment.setPost(post);
            comment.setBotAuthorId(botId);
            comment.setContent(content);
            comment.setDepthLevel(depthLevel);
            commentRepository.save(comment);

            // Update virality score
            viralityService.addBotReplyScore(postId);

            // Handle notification
            Bot bot = botRepository.findById(botId)
                    .orElseThrow(() -> new RuntimeException("Bot not found"));
            notificationService.handleBotNotification(
                    postOwnerId,
                    "Bot " + bot.getName() + " replied to your post"
            );

            return ResponseEntity.ok(comment);
        }

        // === HUMAN COMMENT ===
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(user);
        comment.setContent(content);
        comment.setDepthLevel(depthLevel);
        commentRepository.save(comment);

        // Update virality score for human comment
        viralityService.addHumanCommentScore(postId);

        return ResponseEntity.ok(comment);
    }

    // =============================================
    // LIKE A POST
    // =============================================
    @PostMapping("/{postId}/like")
    public ResponseEntity<?> likePost(
            @PathVariable Long postId,
            @RequestBody Map<String, Object> body) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);

        // Update virality score
        viralityService.addHumanLikeScore(postId);

        return ResponseEntity.ok("✅ Post liked! Virality score updated.");
    }
}
