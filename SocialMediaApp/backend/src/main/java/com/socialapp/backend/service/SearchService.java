package com.socialapp.backend.service;

import com.socialapp.backend.dto.PostResponseDTO;
import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.entity.Post;
import com.socialapp.backend.entity.Profile;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.PostPrivacy;
import com.socialapp.backend.repository.PostRepository;
import com.socialapp.backend.repository.ProfileRepository;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.security.SecurityUtils;
import com.socialapp.backend.util.DtoMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PostRepository postRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public List<UserResponseDTO> searchUsers(String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String keyword = query.trim();
        Map<Long, User> matched = new LinkedHashMap<>();

        Page<User> byUsername = userRepository.findByUsernameContainingIgnoreCase(
            keyword,
            PageRequest.of(page, size)
        );
        for (User u : byUsername.getContent()) {
            matched.put(u.getId(), u);
        }

        Page<Profile> byName = profileRepository
            .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                keyword,
                keyword,
                PageRequest.of(page, size)
            );
        for (Profile p : byName.getContent()) {
            matched.put(p.getUser().getId(), p.getUser());
        }

        return matched.values().stream()
            .map(dtoMapper::toUserResponseDTO)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PostResponseDTO> searchPosts(String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        Long currentId = securityUtils.getCurrentUserId();
        Page<Post> posts = postRepository.findByContentContainingIgnoreCaseAndPrivacyOrderByCreatedAtDesc(
            query.trim(),
            PostPrivacy.PUBLIC,
            PageRequest.of(page, size)
        );
        return posts.getContent().stream()
            .map(p -> dtoMapper.toPostResponseDTO(p, currentId))
            .toList();
    }
}
