package com.niw.realtime_chat_server.global.security;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.niw.realtime_chat_server.domain.auth.controller.AuthController;
import com.niw.realtime_chat_server.domain.auth.service.AuthService;
import com.niw.realtime_chat_server.domain.room.controller.RoomController;
import com.niw.realtime_chat_server.domain.room.service.RoomService;
import com.niw.realtime_chat_server.domain.user.entity.User;
import com.niw.realtime_chat_server.global.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({AuthController.class, RoomController.class})
@Import(SecurityConfig.class)
class ApiSecurityTest {

    @Autowired MockMvc mvc;
    @MockitoBean FirebaseAuth firebaseAuth;
    @MockitoBean AuthService authService;
    @MockitoBean RoomService roomService;

    @Test
    void loginReceivesVerifiedToken() throws Exception {
        FirebaseToken token = mock(FirebaseToken.class);
        when(firebaseAuth.verifyIdToken("valid")).thenReturn(token);
        when(authService.login(token)).thenReturn(mock(User.class));

        mvc.perform(post("/api/auth/login").header("Authorization", "Bearer valid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        verify(firebaseAuth).verifyIdToken("valid");
        verify(authService).login(token);
    }

    @Test
    void roomsRequireTokenOnEveryRequest() throws Exception {
        when(firebaseAuth.verifyIdToken("valid")).thenReturn(mock(FirebaseToken.class));
        mvc.perform(get("/api/rooms").header("Authorization", "Bearer valid"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/rooms")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/rooms")).andExpect(status().isUnauthorized());
        verify(roomService, never()).createRoom();
    }

    @Test
    void expiredTokenReturnsBearerChallenge() throws Exception {
        FirebaseAuthException error = mock(FirebaseAuthException.class);
        when(error.getAuthErrorCode()).thenReturn(AuthErrorCode.EXPIRED_ID_TOKEN);
        when(firebaseAuth.verifyIdToken("expired")).thenThrow(error);

        mvc.perform(post("/api/auth/login").header("Authorization", "Bearer expired"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.ok").value(false));
        verifyNoInteractions(authService);
    }
}
