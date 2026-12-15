package com.niw.realtime_chat_server.domain.chat.handler;

import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.niw.realtime_chat_server.domain.room.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Slf4j
@Component
@NullMarked
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final int SEND_TIME_LIMIT_MS = 10_000;
    private static final int BUFFER_SIZE_LIMIT_BYTES = 512 * 1024;
    private static final String ROOM_ID = "roomId";

    private final RoomService roomService;
    private final Map<Long, Map<String, WebSocketSession>> roomSessions = new ConcurrentHashMap<>();

    private @Nullable Long extractRoomId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) return null;

        String path = uri.getPath();
        try {
            return Long.valueOf(path.substring(path.lastIndexOf('/') + 1));
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        Long roomId = extractRoomId(session);
        if (roomId == null || !roomService.existsById(roomId)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        session.getAttributes().put(ROOM_ID, roomId);
        var decorated = new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT_BYTES);
        roomSessions.compute(roomId, (id, sessions) -> {
            if (sessions == null) {
                sessions = new ConcurrentHashMap<>();
            }

            sessions.put(session.getId(), decorated);
            return sessions;
        });
        log.info("채팅방 입장 roomId={} sessionId={}", roomId, session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long roomId = (Long) session.getAttributes().get(ROOM_ID);
        if (roomId == null) return;

        Map<String, WebSocketSession> sessions = roomSessions.getOrDefault(roomId, Map.of());
        for (WebSocketSession recipient : sessions.values()) {
            if (!recipient.isOpen()) continue;

            try {
                recipient.sendMessage(message);
            } catch (Exception e) {
                log.warn("메시지 전송 실패 roomId={} sessionId={}", roomId, recipient.getId(), e);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long roomId = (Long) session.getAttributes().get(ROOM_ID);
        if (roomId == null) return;

        roomSessions.computeIfPresent(roomId, (id, sessions) -> {
            sessions.remove(session.getId());
            return sessions.isEmpty() ? null : sessions;
        });
        log.info("채팅방 퇴장 roomId={} sessionId={} code={}", roomId, session.getId(), status.getCode());
    }
}
