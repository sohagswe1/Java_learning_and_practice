package com.socialapp.backend.entity;

import com.socialapp.backend.enums.FriendshipStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
    name = "friendships",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_friendships_requester_addressee", columnNames = {"requester_id", "addressee_id"})
    },
    indexes = {
        @Index(name = "idx_friendships_requester_id", columnList = "requester_id"),
        @Index(name = "idx_friendships_addressee_id", columnList = "addressee_id"),
        @Index(name = "idx_friendships_status", columnList = "status")
    }
)
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "requester_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_friendships_requester")
    )
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "addressee_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_friendships_addressee")
    )
    private User addressee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FriendshipStatus status = FriendshipStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Friendship() {
    }

    public Friendship(User requester, User addressee) {
        this.requester = requester;
        this.addressee = addressee;
        this.status = FriendshipStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        validateNotSelf();
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        validateNotSelf();
        this.updatedAt = Instant.now();
    }

    private void validateNotSelf() {
        if (requester != null && addressee != null
                && requester.getId() != null
                && Objects.equals(requester.getId(), addressee.getId())) {
            throw new IllegalStateException("A user cannot send a friend request to themselves.");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getRequester() {
        return requester;
    }

    public void setRequester(User requester) {
        this.requester = requester;
    }

    public User getAddressee() {
        return addressee;
    }

    public void setAddressee(User addressee) {
        this.addressee = addressee;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
