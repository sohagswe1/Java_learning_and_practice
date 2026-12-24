package com.socialapp.backend.entity;

import com.socialapp.backend.enums.ReactionType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "likes",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_likes_user_post", columnNames = {"user_id", "post_id"}),
        @UniqueConstraint(name = "uk_likes_user_comment", columnNames = {"user_id", "comment_id"}),
        @UniqueConstraint(name = "uk_likes_user_reply", columnNames = {"user_id", "reply_id"})
    },
    indexes = {
        @Index(name = "idx_likes_post_id", columnList = "post_id"),
        @Index(name = "idx_likes_comment_id", columnList = "comment_id"),
        @Index(name = "idx_likes_reply_id", columnList = "reply_id")
    }
)
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_likes_user")
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "post_id",
        foreignKey = @ForeignKey(name = "fk_likes_post")
    )
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "comment_id",
        foreignKey = @ForeignKey(name = "fk_likes_comment")
    )
    private Comment comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "reply_id",
        foreignKey = @ForeignKey(name = "fk_likes_reply")
    )
    private Reply reply;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction_type", nullable = false, length = 20)
    private ReactionType reactionType = ReactionType.LIKE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Like() {
    }

    @PrePersist
    protected void onCreate() {
        validateSingleTarget();
        this.createdAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        validateSingleTarget();
    }

    private void validateSingleTarget() {
        int targets = 0;
        if (post != null) targets++;
        if (comment != null) targets++;
        if (reply != null) targets++;
        if (targets != 1) {
            throw new IllegalStateException("A Like must reference exactly one target: post, comment, or reply.");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Post getPost() {
        return post;
    }

    public void setPost(Post post) {
        this.post = post;
    }

    public Comment getComment() {
        return comment;
    }

    public void setComment(Comment comment) {
        this.comment = comment;
    }

    public Reply getReply() {
        return reply;
    }

    public void setReply(Reply reply) {
        this.reply = reply;
    }

    public ReactionType getReactionType() {
        return reactionType;
    }

    public void setReactionType(ReactionType reactionType) {
        this.reactionType = reactionType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
