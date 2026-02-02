package com.pulse.model.dto.response;

import com.pulse.model.entity.common.User;

import java.time.Instant;

public final class UserDataResponse {

    private final Long id;
    private final String fullName;
    private final String email;
    private final boolean isVerified;
    private final boolean isActive;
    private final boolean isDisabled;
    private final Instant createdAt;
    private final Instant updatedAt;

    private UserDataResponse(
            Long id,
            String fullName,
            String email,
            boolean isVerified,
            boolean isActive,
            boolean isDisabled,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.isVerified = isVerified;
        this.isActive = isActive;
        this.isDisabled = isDisabled;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static UserDataResponse from(User user) {
        return new UserDataResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.isVerified(),
                user.isActive(),
                user.isDisabled(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    @Override
    public String toString() {
        return "UserDataResponse{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", isVerified=" + isVerified +
                ", isActive=" + isActive +
                ", isDisabled=" + isDisabled +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}