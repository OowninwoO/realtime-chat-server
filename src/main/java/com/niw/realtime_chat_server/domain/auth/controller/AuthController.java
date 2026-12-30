package com.niw.realtime_chat_server.domain.auth.controller;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuthException;
import com.niw.realtime_chat_server.domain.auth.dto.LoginResponse;
import com.niw.realtime_chat_server.domain.auth.service.AuthService;
import com.niw.realtime_chat_server.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@NullMarked
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) @Nullable String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return unauthorized("인증 토큰이 필요합니다.");
        }

        String idToken = authorization.substring(BEARER_PREFIX.length()).trim();
        if (idToken.isBlank()) {
            return unauthorized("인증 토큰이 필요합니다.");
        }

        try {
            LoginResponse response = LoginResponse.from(authService.login(idToken));
            return ResponseEntity.ok(ApiResponse.success("로그인 성공", response));
        } catch (FirebaseAuthException ex) {
            AuthErrorCode code = ex.getAuthErrorCode();
            if (code == AuthErrorCode.INVALID_ID_TOKEN || code == AuthErrorCode.EXPIRED_ID_TOKEN || code == AuthErrorCode.REVOKED_ID_TOKEN) {
                return unauthorized("유효하지 않은 인증 토큰입니다.");
            }

            log.error("Firebase 인증 처리 실패", ex);
            return ResponseEntity.internalServerError().body(ApiResponse.failure("인증 처리 실패"));
        } catch (Exception ex) {
            log.error("로그인 처리 실패", ex);
            return ResponseEntity.internalServerError().body(ApiResponse.failure("로그인 처리 실패"));
        }
    }

    private ResponseEntity<ApiResponse<?>> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .body(ApiResponse.failure(message));
    }
}
