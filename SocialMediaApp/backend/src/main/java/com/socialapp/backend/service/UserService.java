package com.socialapp.backend.service;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.security.SecurityUtils;
import com.socialapp.backend.util.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser() {
        return dtoMapper.toUserResponseDTO(securityUtils.getCurrentUser());
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return dtoMapper.toUserResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return dtoMapper.toUserResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllActiveUsers() {
        return userRepository.findByIsActiveTrue().stream()
            .map(dtoMapper::toUserResponseDTO)
            .toList();
    }

    @Transactional
    public void deactivateCurrentAccount() {
        User current = securityUtils.getCurrentUser();
        current.setActive(false);
        userRepository.save(current);
    }
}
