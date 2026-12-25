package com.socialapp.backend.service;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.dto.UserUpdateDTO;
import com.socialapp.backend.entity.Profile;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.repository.ProfileRepository;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.security.SecurityUtils;
import com.socialapp.backend.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final ModelMapper modelMapper;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public UserResponseDTO getMyProfile() {
        return dtoMapper.toUserResponseDTO(securityUtils.getCurrentUser());
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getProfileByUserId(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return dtoMapper.toUserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO updateMyProfile(UserUpdateDTO updateDTO) {
        User current = securityUtils.getCurrentUser();
        Profile profile = profileRepository.findByUserId(current.getId())
            .orElseGet(() -> {
                Profile p = new Profile();
                p.setUser(current);
                return p;
            });

        modelMapper.map(updateDTO, profile);
        profileRepository.save(profile);

        return dtoMapper.toUserResponseDTO(current);
    }
}
