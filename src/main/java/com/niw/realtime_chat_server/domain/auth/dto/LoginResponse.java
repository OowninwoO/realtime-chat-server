package com.niw.realtime_chat_server.domain.auth.dto;

import com.niw.realtime_chat_server.domain.user.entity.User;

public record LoginResponse(Long id, String provider, String email, String displayName, String profileImageUrl) {
    public static LoginResponse from(User user) {
        return new LoginResponse(user.getId(), user.getProvider(), user.getEmail(), user.getDisplayName(), user.getProfileImageUrl());
    }
}
