package com.niw.realtime_chat_server.domain.room.repository;

import com.niw.realtime_chat_server.domain.room.entity.Room;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@NullMarked
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findAllByOrderByIdDesc();
}
