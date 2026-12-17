package com.niw.realtime_chat_server.domain.room.service;

import com.niw.realtime_chat_server.domain.room.model.Room;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class RoomService {

    private final Map<Long, Room> rooms = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public boolean existsById(Long roomId) {
        return rooms.containsKey(roomId);
    }

    public Room createRoom() {
        Long roomId = sequence.incrementAndGet();
        Room room = new Room(roomId, "채팅방 " + roomId);

        rooms.put(roomId, room);
        log.info("채팅방 생성 완료 roomId={} name={}", roomId, room.getName());

        return room;
    }

    public List<Room> getRooms() {
        return rooms.values().stream()
                .sorted(Comparator.comparing(Room::getId).reversed())
                .toList();
    }
}
