package com.socialapp.backend.repository;

import com.socialapp.backend.entity.Like;
import com.socialapp.backend.enums.ReactionType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikeRepository extends JpaRepository<Like, Long> {

    // Post likes
    Optional<Like> findByUserIdAndPostId(Long userId, Long postId);

    boolean existsByUserIdAndPostId(Long userId, Long postId);

    long countByPostId(Long postId);

    long countByPostIdAndReactionType(Long postId, ReactionType reactionType);

    List<Like> findByPostId(Long postId);

    void deleteByUserIdAndPostId(Long userId, Long postId);

    // Comment likes
    Optional<Like> findByUserIdAndCommentId(Long userId, Long commentId);

    boolean existsByUserIdAndCommentId(Long userId, Long commentId);

    long countByCommentId(Long commentId);

    void deleteByUserIdAndCommentId(Long userId, Long commentId);

    // Reply likes
    Optional<Like> findByUserIdAndReplyId(Long userId, Long replyId);

    boolean existsByUserIdAndReplyId(Long userId, Long replyId);

    long countByReplyId(Long replyId);

    void deleteByUserIdAndReplyId(Long userId, Long replyId);
}
