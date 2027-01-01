package com.niw.realtime_chat_server.global.security;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.niw.realtime_chat_server.global.response.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@Slf4j
@NullMarked
@RequiredArgsConstructor
public class FirebaseAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final FirebaseAuth firebaseAuth;
    private final ObjectMapper mapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            unauthorized(response, "인증 토큰이 필요합니다.");
            return;
        }

        String idToken = header.substring(BEARER_PREFIX.length()).trim();
        if (idToken.isBlank()) {
            unauthorized(response, "인증 토큰이 필요합니다.");
            return;
        }

        try {
            FirebaseToken token = firebaseAuth.verifyIdToken(idToken);

            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(token, null, List.of()));
            SecurityContextHolder.setContext(context);
        } catch (FirebaseAuthException ex) {
            AuthErrorCode code = ex.getAuthErrorCode();
            if (code == AuthErrorCode.INVALID_ID_TOKEN || code == AuthErrorCode.EXPIRED_ID_TOKEN || code == AuthErrorCode.REVOKED_ID_TOKEN) {
                unauthorized(response, "유효하지 않은 인증 토큰입니다.");
            } else {
                log.error("Firebase 인증 처리 실패", ex);
                writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "인증 처리 실패");
            }
            return;
        } catch (Exception ex) {
            log.error("인증 처리 중 예기치 않은 오류 발생", ex);
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "인증 처리 실패");
            return;
        }

        chain.doFilter(request, response);
    }

    private void unauthorized(HttpServletResponse response, String message) throws IOException {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        writeError(response, HttpServletResponse.SC_UNAUTHORIZED, message);
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(response.getOutputStream(), ApiResponse.failure(message));
    }
}
