package com.skg.eventorganisers.service.impl;

import com.skg.eventorganisers.dto.request.LoginRequestDTO;
import com.skg.eventorganisers.dto.request.RegisterRequestDTO;
import com.skg.eventorganisers.dto.response.LoginResponseDTO;
import com.skg.eventorganisers.dto.response.UserResponseDTO;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.UserRole;
import com.skg.eventorganisers.exception.DuplicateResourceException;
import com.skg.eventorganisers.exception.ResourceNotFoundException;
import com.skg.eventorganisers.mapper.UserMapper;
import com.skg.eventorganisers.repository.UserRepository;
import com.skg.eventorganisers.security.JwtService;
import com.skg.eventorganisers.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Registration and login use case implementation.
 *
 * <p>Registration always assigns the CUSTOMER role; administrators are
 * promoted explicitly (see the README operations section).</p>
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered: " + email);
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.CUSTOMER);

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        String email = normalizeEmail(request.getEmail());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(jwtService.getExpirationMs() / 1000);

        return new LoginResponseDTO(token, "Bearer", expiresAt, UserMapper.toResponse(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getProfile(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return UserMapper.toResponse(user);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
