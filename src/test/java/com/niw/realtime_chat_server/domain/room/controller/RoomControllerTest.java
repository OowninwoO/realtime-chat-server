package com.niw.realtime_chat_server.domain.room.controller;

import com.niw.realtime_chat_server.domain.room.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RoomControllerTest {

    @Test
    void listsRoomsNewestFirst() throws Exception {
        RoomService service = new RoomService();
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new RoomController(service)).build();

        mvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        service.createRoom();
        service.createRoom();

        mvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].name").value("채팅방 2"))
                .andExpect(jsonPath("$[1].id").value(1));
    }
}
