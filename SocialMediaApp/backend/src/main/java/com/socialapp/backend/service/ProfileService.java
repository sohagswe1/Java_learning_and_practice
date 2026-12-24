package com.socialapp.backend.service;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.dto.UserUpdateDTO;
import com.socialapp.backend.entity.Profile;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.repository.ProfileRepository;
import com.socialapp.backend.repository.UserRepository;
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
    private final ModelMapper modelMapper;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public UserResponseDTO getProfileByUserId(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return dtoMapper.toUserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO updateProfile(Long userId, UserUpdateDTO updateDTO) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Profile profile = profileRepository.findByUserId(userId)
            .orElseGet(() -> {
                Profile p = new Profile();
                p.setUser(user);
                return p;
            });

        // ModelMapper skips null fields (configured in ModelMapperConfig)
        modelMapper.map(updateDTO, profile);
        profileRepository.save(profile);

        return dtoMapper.toUserResponseDTO(user);
    }
}
