package com.skg.eventorganisers.mapper;

import com.skg.eventorganisers.dto.response.UserResponseDTO;
import com.skg.eventorganisers.entity.User;

/**
 * Maps {@link User} entities to response DTOs. Entities never leave the
 * service layer directly.
 */
public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }
}
