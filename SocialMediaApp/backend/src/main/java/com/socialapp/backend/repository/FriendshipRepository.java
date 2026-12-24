package com.socialapp.backend.repository;

import com.socialapp.backend.entity.Friendship;
import com.socialapp.backend.enums.FriendshipStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    Optional<Friendship> findByRequesterIdAndAddresseeId(Long requesterId, Long addresseeId);

    boolean existsByRequesterIdAndAddresseeId(Long requesterId, Long addresseeId);

    @Query("""
        SELECT f FROM Friendship f
        WHERE (f.requester.id = :userA AND f.addressee.id = :userB)
           OR (f.requester.id = :userB AND f.addressee.id = :userA)
    """)
    Optional<Friendship> findBetweenUsers(@Param("userA") Long userA, @Param("userB") Long userB);

    List<Friendship> findByAddresseeIdAndStatusOrderByCreatedAtDesc(
        Long addresseeId,
        FriendshipStatus status
    );

    List<Friendship> findByRequesterIdAndStatusOrderByCreatedAtDesc(
        Long requesterId,
        FriendshipStatus status
    );

    @Query("""
        SELECT f FROM Friendship f
        WHERE (f.requester.id = :userId OR f.addressee.id = :userId)
          AND f.status = :status
    """)
    List<Friendship> findByUserIdAndStatus(
        @Param("userId") Long userId,
        @Param("status") FriendshipStatus status
    );
}
