package com.niw.realtime_chat_server.domain.room.repository;

import com.niw.realtime_chat_server.domain.room.entity.Room;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryRoomRepository implements RoomRepository {

    private final Map<Long, Room> rooms = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public boolean existsById(Long roomId) {
        return rooms.containsKey(roomId);
    }

    @Override
    public Room create() {
        Long roomId = sequence.incrementAndGet();
        Instant now = Instant.now();
        Room room = new Room(roomId, "채팅방 " + roomId, now, now);

        rooms.put(roomId, room);

        return room;
    }

    @Override
    public List<Room> findAll() {
        return rooms.values().stream()
                .sorted(Comparator.comparing(Room::getId).reversed())
                .toList();
    }
}
