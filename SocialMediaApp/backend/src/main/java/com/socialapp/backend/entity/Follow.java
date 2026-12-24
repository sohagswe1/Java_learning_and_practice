package com.socialapp.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
    name = "follows",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_follows_follower_following", columnNames = {"follower_id", "following_id"})
    },
    indexes = {
        @Index(name = "idx_follows_follower_id", columnList = "follower_id"),
        @Index(name = "idx_follows_following_id", columnList = "following_id")
    }
)
public class Follow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "follower_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_follows_follower")
    )
    private User follower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "following_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_follows_following")
    )
    private User following;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Follow() {
    }

    public Follow(User follower, User following) {
        this.follower = follower;
        this.following = following;
    }

    @PrePersist
    protected void onCreate() {
        if (follower != null && following != null
                && follower.getId() != null
                && Objects.equals(follower.getId(), following.getId())) {
            throw new IllegalStateException("A user cannot follow themselves.");
        }
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getFollower() {
        return follower;
    }

    public void setFollower(User follower) {
        this.follower = follower;
    }

    public User getFollowing() {
        return following;
    }

    public void setFollowing(User following) {
        this.following = following;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
