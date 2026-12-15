package com.niw.realtime_chat_server.domain.room.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Room {

    private final Long id;
    private String name;

    public void changeName(String name) {
        this.name = name;
    }
}
