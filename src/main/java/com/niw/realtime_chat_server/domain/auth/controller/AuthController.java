package com.niw.realtime_chat_server.domain.auth.controller;

import com.google.firebase.auth.FirebaseToken;
import com.niw.realtime_chat_server.domain.auth.dto.LoginResponse;
import com.niw.realtime_chat_server.domain.auth.service.AuthService;
import com.niw.realtime_chat_server.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@NullMarked
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@AuthenticationPrincipal FirebaseToken token) {
        try {
            LoginResponse response = LoginResponse.from(authService.login(token));
            return ResponseEntity.ok(ApiResponse.success("로그인 성공", response));
        } catch (Exception ex) {
            log.error("로그인 처리 실패", ex);
            return ResponseEntity.internalServerError().body(ApiResponse.failure("로그인 처리 실패"));
        }
    }
}
