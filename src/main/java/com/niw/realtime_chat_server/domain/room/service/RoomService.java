package com.niw.realtime_chat_server.domain.room.service;

import com.niw.realtime_chat_server.domain.room.model.Room;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RoomService {

    private final Map<Long, Room> rooms = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Room createRoom() {
        Long roomId = sequence.incrementAndGet();
        Room room = new Room(roomId, "채팅방 " + roomId);

        rooms.put(roomId, room);

        return room;
    }
}
