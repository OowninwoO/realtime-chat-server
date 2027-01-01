package com.niw.realtime_chat_server.domain.room.repository;

import com.niw.realtime_chat_server.domain.room.entity.Room;

import java.util.List;

public interface RoomRepository {

    Room create();

    boolean existsById(Long roomId);

    List<Room> findAll();
}
