package com.socialapp.backend.repository;

import com.socialapp.backend.entity.Post;
import com.socialapp.backend.enums.PostPrivacy;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    Page<Post> findByPrivacyOrderByCreatedAtDesc(PostPrivacy privacy, Pageable pageable);

    Page<Post> findByAuthorIdInOrderByCreatedAtDesc(List<Long> authorIds, Pageable pageable);

    Page<Post> findByAuthorIdAndPrivacyOrderByCreatedAtDesc(
        Long authorId,
        PostPrivacy privacy,
        Pageable pageable
    );

    Page<Post> findByContentContainingIgnoreCaseAndPrivacyOrderByCreatedAtDesc(
        String keyword,
        PostPrivacy privacy,
        Pageable pageable
    );

    long countByAuthorId(Long authorId);
}
