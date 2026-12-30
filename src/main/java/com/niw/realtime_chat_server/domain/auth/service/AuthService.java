package com.niw.realtime_chat_server.domain.auth.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.niw.realtime_chat_server.domain.user.entity.User;
import com.niw.realtime_chat_server.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final FirebaseAuth firebaseAuth;
    private final UserRepository userRepository;

    public User login(String idToken) throws FirebaseAuthException {
        FirebaseToken token = firebaseAuth.verifyIdToken(idToken);

        return userRepository.findByFirebaseUid(token.getUid())
                .orElseGet(() -> register(token));
    }

    private User register(FirebaseToken token) {
        User user = new User(token.getUid(), extractProvider(token), token.getEmail(), token.getName(), token.getPicture());

        return userRepository.save(user);
    }

    private @Nullable String extractProvider(FirebaseToken token) {
        Object firebase = token.getClaims().get("firebase");
        if (!(firebase instanceof Map<?, ?> claims)) {
            return null;
        }

        Object provider = claims.get("sign_in_provider");
        if (!(provider instanceof String value)) {
            return null;
        }

        return value;
    }
}
