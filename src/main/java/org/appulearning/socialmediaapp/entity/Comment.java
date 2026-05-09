package org.appulearning.socialmediaapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;

    private Long botAuthorId; // if comment is by a bot

    @Column(columnDefinition = "TEXT")
    private String content;

    private int depthLevel;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
