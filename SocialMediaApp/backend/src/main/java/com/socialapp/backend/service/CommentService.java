package com.socialapp.backend.service;

import com.socialapp.backend.dto.CommentResponseDTO;
import com.socialapp.backend.dto.CreateCommentDTO;
import com.socialapp.backend.entity.Comment;
import com.socialapp.backend.entity.Post;
import com.socialapp.backend.entity.Profile;
import com.socialapp.backend.entity.Reply;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.NotificationType;
import com.socialapp.backend.exception.BadRequestException;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.exception.UnauthorizedException;
import com.socialapp.backend.repository.CommentRepository;
import com.socialapp.backend.repository.LikeRepository;
import com.socialapp.backend.repository.PostRepository;
import com.socialapp.backend.repository.ProfileRepository;
import com.socialapp.backend.repository.ReplyRepository;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.util.DtoMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ReplyRepository replyRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final ProfileRepository profileRepository;
    private final NotificationService notificationService;
    private final ModelMapper modelMapper;
    private final DtoMapper dtoMapper;

    @Transactional
    public CommentResponseDTO addComment(Long postId, Long authorId, CreateCommentDTO request) {
        User author = userRepository.findById(authorId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + authorId));
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        Comment comment = modelMapper.map(request, Comment.class);
        comment.setPost(post);
        comment.setAuthor(author);
        Comment saved = commentRepository.save(comment);

        notificationService.createNotification(
            post.getAuthor(),
            author,
            NotificationType.COMMENT,
            author.getUsername() + " commented on your post",
            post.getId()
        );

        return dtoMapper.toCommentResponseDTO(saved, authorId);
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsByPost(Long postId, Long viewerId, int page, int size) {
        Page<Comment> commentPage = commentRepository.findByPostIdOrderByCreatedAtAsc(
            postId,
            PageRequest.of(page, size)
        );
        return commentPage.getContent().stream()
            .map(c -> dtoMapper.toCommentResponseDTO(c, viewerId))
            .toList();
    }

    @Transactional
    public void deleteComment(Long commentId, Long requesterId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        boolean isCommentAuthor = comment.getAuthor().getId().equals(requesterId);
        boolean isPostAuthor = comment.getPost().getAuthor().getId().equals(requesterId);
        if (!isCommentAuthor && !isPostAuthor) {
            throw new UnauthorizedException("You cannot delete this comment");
        }
        commentRepository.delete(comment);
    }

    @Transactional
    public Map<String, Object> addReply(Long commentId, Long authorId, String content) {
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Reply content is required");
        }
        User author = userRepository.findById(authorId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + authorId));
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        Reply reply = new Reply(comment, author, content.trim());
        Reply saved = replyRepository.save(reply);

        notificationService.createNotification(
            comment.getAuthor(),
            author,
            NotificationType.REPLY,
            author.getUsername() + " replied to your comment",
            comment.getPost().getId()
        );

        return toReplyMap(saved, authorId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRepliesByComment(Long commentId, Long viewerId) {
        return replyRepository.findByCommentIdOrderByCreatedAtAsc(commentId).stream()
            .map(r -> toReplyMap(r, viewerId))
            .toList();
    }

    @Transactional
    public void deleteReply(Long replyId, Long requesterId) {
        Reply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new ResourceNotFoundException("Reply not found with id: " + replyId));
        if (!reply.getAuthor().getId().equals(requesterId)) {
            throw new UnauthorizedException("You can only delete your own replies");
        }
        replyRepository.delete(reply);
    }

    private Map<String, Object> toReplyMap(Reply reply, Long currentUserId) {
        User author = reply.getAuthor();
        Profile profile = profileRepository.findByUserId(author.getId()).orElse(null);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", reply.getId());
        map.put("commentId", reply.getComment().getId());
        map.put("authorId", author.getId());
        map.put("authorUsername", author.getUsername());
        map.put("authorFullName", dtoMapper.buildFullName(author, profile));
        map.put("authorProfilePictureUrl", profile != null ? profile.getProfilePictureUrl() : null);
        map.put("content", reply.getContent());
        map.put("likeCount", likeRepository.countByReplyId(reply.getId()));
        map.put(
            "likedByCurrentUser",
            currentUserId != null && likeRepository.existsByUserIdAndReplyId(currentUserId, reply.getId())
        );
        map.put("createdAt", reply.getCreatedAt());
        map.put("updatedAt", reply.getUpdatedAt());
        return map;
    }
}
