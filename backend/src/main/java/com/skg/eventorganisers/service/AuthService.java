package com.skg.eventorganisers.service;

import com.skg.eventorganisers.dto.request.LoginRequestDTO;
import com.skg.eventorganisers.dto.request.RegisterRequestDTO;
import com.skg.eventorganisers.dto.response.LoginResponseDTO;
import com.skg.eventorganisers.dto.response.UserResponseDTO;

public interface AuthService {

    UserResponseDTO register(RegisterRequestDTO request);

    LoginResponseDTO login(LoginRequestDTO request);

    UserResponseDTO getProfile(String email);
}
