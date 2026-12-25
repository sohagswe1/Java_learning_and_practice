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
import com.socialapp.backend.security.SecurityUtils;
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
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @Transactional
    public Map<String, Object> togglePostLike(Long postId, ReactionType reactionType) {
        User current = securityUtils.getCurrentUser();
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        ReactionType type = reactionType != null ? reactionType : ReactionType.LIKE;

        Optional<Like> existing = likeRepository.findByUserIdAndPostId(current.getId(), postId);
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
            like.setUser(current);
            like.setPost(post);
            like.setReactionType(type);
            likeRepository.save(like);
            liked = true;
            activeReaction = type;

            notificationService.createNotification(
                post.getAuthor(),
                current,
                NotificationType.LIKE_POST,
                current.getUsername() + " reacted to your post",
                postId
            );
        }

        return buildResult(liked, activeReaction, likeRepository.countByPostId(postId));
    }

    @Transactional
    public Map<String, Object> toggleCommentLike(Long commentId, ReactionType reactionType) {
        User current = securityUtils.getCurrentUser();
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
        ReactionType type = reactionType != null ? reactionType : ReactionType.LIKE;

        Optional<Like> existing = likeRepository.findByUserIdAndCommentId(current.getId(), commentId);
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
            like.setUser(current);
            like.setComment(comment);
            like.setReactionType(type);
            likeRepository.save(like);
            liked = true;
            activeReaction = type;

            notificationService.createNotification(
                comment.getAuthor(),
                current,
                NotificationType.LIKE_COMMENT,
                current.getUsername() + " reacted to your comment",
                comment.getPost().getId()
            );
        }

        return buildResult(liked, activeReaction, likeRepository.countByCommentId(commentId));
    }

    @Transactional
    public Map<String, Object> toggleReplyLike(Long replyId, ReactionType reactionType) {
        User current = securityUtils.getCurrentUser();
        Reply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new ResourceNotFoundException("Reply not found with id: " + replyId));
        ReactionType type = reactionType != null ? reactionType : ReactionType.LIKE;

        Optional<Like> existing = likeRepository.findByUserIdAndReplyId(current.getId(), replyId);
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
            like.setUser(current);
            like.setReply(reply);
            like.setReactionType(type);
            likeRepository.save(like);
            liked = true;
            activeReaction = type;

            notificationService.createNotification(
                reply.getAuthor(),
                current,
                NotificationType.LIKE_REPLY,
                current.getUsername() + " reacted to your reply",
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
