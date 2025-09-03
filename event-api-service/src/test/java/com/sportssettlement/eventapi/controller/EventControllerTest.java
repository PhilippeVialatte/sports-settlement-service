package com.sportssettlement.eventapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportssettlement.eventapi.model.EventResultRequest;
import com.sportssettlement.eventapi.service.KafkaPublisherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KafkaPublisherService kafkaPublisherService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void submitEventResult_ValidRequest_ReturnsAccepted() throws Exception {
        EventResultRequest request = new EventResultRequest();
        request.setEventName("Team A vs Team B");
        request.setWinnerId("team-a");

        mockMvc.perform(post("/events/evt-123/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());

        verify(kafkaPublisherService).publishEventOutcome(any());
    }

    @Test
    void submitEventResult_InvalidRequest_ReturnsBadRequest() throws Exception {
        EventResultRequest request = new EventResultRequest();
        // Missing required fields

        mockMvc.perform(post("/events/evt-123/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actuatorHealth_ReturnsOk() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}