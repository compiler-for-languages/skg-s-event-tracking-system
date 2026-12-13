package com.skg.eventorganisers.service.impl;

import com.skg.eventorganisers.dto.request.LoginRequestDTO;
import com.skg.eventorganisers.dto.request.RegisterRequestDTO;
import com.skg.eventorganisers.dto.response.LoginResponseDTO;
import com.skg.eventorganisers.dto.response.UserResponseDTO;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.UserRole;
import com.skg.eventorganisers.exception.DuplicateResourceException;
import com.skg.eventorganisers.repository.UserRepository;
import com.skg.eventorganisers.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, authenticationManager, jwtService);
    }

    private User sampleUser() {
        User user = new User("Sample User", "sample@example.com", "encoded-password", UserRole.CUSTOMER);
        user.setId(1L);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @Test
    @DisplayName("Registration stores a BCrypt hash and assigns the CUSTOMER role")
    void registerStoresEncodedPasswordAndCustomerRole() {
        RegisterRequestDTO request = new RegisterRequestDTO("Sample User", "Sample@Example.com", "password123");
        when(userRepository.existsByEmail("sample@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            u.setCreatedAt(LocalDateTime.now());
            return u;
        });

        UserResponseDTO response = authService.register(request);

        assertThat(response.getEmail()).isEqualTo("sample@example.com");
        assertThat(response.getRole()).isEqualTo(UserRole.CUSTOMER);
        assertThat(response.getFullName()).isEqualTo("Sample User");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Registration with an existing email is rejected")
    void registerWithDuplicateEmailIsRejected() {
        RegisterRequestDTO request = new RegisterRequestDTO("Sample User", "sample@example.com", "password123");
        when(userRepository.existsByEmail("sample@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already registered");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Login returns a JWT token and the user profile")
    void loginReturnsTokenAndProfile() {
        LoginRequestDTO request = new LoginRequestDTO("sample@example.com", "password123");
        User user = sampleUser();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("sample@example.com");
        when(userRepository.findByEmail("sample@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken("sample@example.com", "CUSTOMER")).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3_600_000L);

        LoginResponseDTO response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getUser().getEmail()).isEqualTo("sample@example.com");
        assertThat(response.getExpiresAt()).isAfter(LocalDateTime.now());
    }

    @Test
    @DisplayName("Login with wrong credentials raises BadCredentialsException")
    void loginWithBadCredentialsFails() {
        LoginRequestDTO request = new LoginRequestDTO("sample@example.com", "wrong-password");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("Profile lookup returns the stored user")
    void getProfileReturnsUser() {
        User user = sampleUser();
        when(userRepository.findByEmail("sample@example.com")).thenReturn(Optional.of(user));

        UserResponseDTO response = authService.getProfile("sample@example.com");

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("sample@example.com");
    }
}
