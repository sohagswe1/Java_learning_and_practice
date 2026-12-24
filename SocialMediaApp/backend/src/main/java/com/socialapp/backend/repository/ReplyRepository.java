package com.socialapp.backend.repository;

import com.socialapp.backend.entity.Reply;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReplyRepository extends JpaRepository<Reply, Long> {

    List<Reply> findByCommentIdOrderByCreatedAtAsc(Long commentId);

    Page<Reply> findByCommentIdOrderByCreatedAtAsc(Long commentId, Pageable pageable);

    long countByCommentId(Long commentId);
}
