package com.socialapp.backend.service;

import com.socialapp.backend.entity.Comment;
import com.socialapp.backend.entity.Like;
import com.socialapp.backend.entity.Post;
import com.socialapp.backend.entity.Reply;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.NotificationType;
import com.socialapp.backend.enums.ReactionType;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.repository.CommentRepository;
import com.socialapp.backend.repository.LikeRepository;
import com.socialapp.backend.repository.PostRepository;
import com.socialapp.backend.repository.ReplyRepository;
import com.socialapp.backend.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ReplyRepository replyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public Map<String, Object> togglePostLike(Long postId, Long userId, ReactionType reactionType) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        ReactionType type = reactionType != null ? reactionType : ReactionType.LIKE;

        Optional<Like> existing = likeRepository.findByUserIdAndPostId(userId, postId);
        boolean liked;
        ReactionType activeReaction;

        if (existing.isPresent()) {
            Like like = existing.get();
            if (like.getReactionType() == type) {
                likeRepository.delete(like);
                liked = false;
                activeReaction = null;
            } else {
                like.setReactionType(type);
                likeRepository.save(like);
                liked = true;
                activeReaction = type;
            }
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setPost(post);
            like.setReactionType(type);
            likeRepository.save(like);
            liked = true;
            activeReaction = type;

            notificationService.createNotification(
                post.getAuthor(),
                user,
                NotificationType.LIKE_POST,
                user.getUsername() + " reacted to your post",
                postId
            );
        }

        return buildResult(liked, activeReaction, likeRepository.countByPostId(postId));
    }

    @Transactional
    public Map<String, Object> toggleCommentLike(Long commentId, Long userId, ReactionType reactionType) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
        ReactionType type = reactionType != null ? reactionType : ReactionType.LIKE;

        Optional<Like> existing = likeRepository.findByUserIdAndCommentId(userId, commentId);
        boolean liked;
        ReactionType activeReaction;

        if (existing.isPresent()) {
            Like like = existing.get();
            if (like.getReactionType() == type) {
                likeRepository.delete(like);
                liked = false;
                activeReaction = null;
            } else {
                like.setReactionType(type);
                likeRepository.save(like);
                liked = true;
                activeReaction = type;
            }
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setComment(comment);
            like.setReactionType(type);
            likeRepository.save(like);
            liked = true;
            activeReaction = type;

            notificationService.createNotification(
                comment.getAuthor(),
                user,
                NotificationType.LIKE_COMMENT,
                user.getUsername() + " reacted to your comment",
                comment.getPost().getId()
            );
        }

        return buildResult(liked, activeReaction, likeRepository.countByCommentId(commentId));
    }

    @Transactional
    public Map<String, Object> toggleReplyLike(Long replyId, Long userId, ReactionType reactionType) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Reply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new ResourceNotFoundException("Reply not found with id: " + replyId));
        ReactionType type = reactionType != null ? reactionType : ReactionType.LIKE;

        Optional<Like> existing = likeRepository.findByUserIdAndReplyId(userId, replyId);
        boolean liked;
        ReactionType activeReaction;

        if (existing.isPresent()) {
            Like like = existing.get();
            if (like.getReactionType() == type) {
                likeRepository.delete(like);
                liked = false;
                activeReaction = null;
            } else {
                like.setReactionType(type);
                likeRepository.save(like);
                liked = true;
                activeReaction = type;
            }
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setReply(reply);
            like.setReactionType(type);
            likeRepository.save(like);
            liked = true;
            activeReaction = type;

            notificationService.createNotification(
                reply.getAuthor(),
                user,
                NotificationType.LIKE_REPLY,
                user.getUsername() + " reacted to your reply",
                reply.getComment().getPost().getId()
            );
        }

        return buildResult(liked, activeReaction, likeRepository.countByReplyId(replyId));
    }

    @Transactional(readOnly = true)
    public long getPostLikeCount(Long postId) {
        return likeRepository.countByPostId(postId);
    }

    private Map<String, Object> buildResult(boolean liked, ReactionType reactionType, long totalLikes) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("liked", liked);
        result.put("reactionType", reactionType);
        result.put("likeCount", totalLikes);
        return result;
    }
}
