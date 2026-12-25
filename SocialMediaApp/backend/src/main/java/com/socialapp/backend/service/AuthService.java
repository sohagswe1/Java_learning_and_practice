package com.socialapp.backend.service;

import com.socialapp.backend.dto.LoginRequestDTO;
import com.socialapp.backend.dto.LoginResponseDTO;
import com.socialapp.backend.dto.RegisterRequestDTO;
import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.entity.Profile;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.Role;
import com.socialapp.backend.exception.BadRequestException;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.security.JwtUtil;
import com.socialapp.backend.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final DtoMapper dtoMapper;

    @Transactional
    public LoginResponseDTO register(RegisterRequestDTO request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email is already registered");
        }

        User user = new User(username, email, passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setActive(true);

        Profile profile = new Profile(user, request.getFirstName(), request.getLastName());
        user.setProfile(profile);

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getUsername());
        UserResponseDTO userDto = dtoMapper.toUserResponseDTO(saved);

        return LoginResponseDTO.builder()
            .token(token)
            .tokenType("Bearer")
            .user(userDto)
            .build();
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        String identifier = request.getUsernameOrEmail().trim();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(identifier, request.getPassword())
        );

        User user = userRepository.findByUsernameOrEmail(identifier, identifier.toLowerCase())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtUtil.generateToken(user.getUsername());
        UserResponseDTO userDto = dtoMapper.toUserResponseDTO(user);

        return LoginResponseDTO.builder()
            .token(token)
            .tokenType("Bearer")
            .user(userDto)
            .build();
    }
}
