package com.niw.realtime_chat_server.domain.room.service;

import com.niw.realtime_chat_server.domain.room.entity.Room;
import com.niw.realtime_chat_server.domain.room.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public boolean existsById(Long roomId) {
        return roomRepository.existsById(roomId);
    }

    @Transactional
    public Room createRoom() {
        Room room = roomRepository.save(new Room("채팅방"));
        room.changeName("채팅방 " + room.getId());
        log.info("채팅방 생성 완료 roomId={} name={}", room.getId(), room.getName());
        return room;
    }

    public List<Room> getRooms() {
        return roomRepository.findAllByOrderByIdDesc();
    }
}
