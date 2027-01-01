package com.niw.realtime_chat_server.domain.room.controller;

import com.niw.realtime_chat_server.domain.room.entity.Room;
import com.niw.realtime_chat_server.domain.room.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Room createRoom() {
        return roomService.createRoom();
    }

    @GetMapping
    public List<Room> getRooms() {
        return roomService.getRooms();
    }
}
