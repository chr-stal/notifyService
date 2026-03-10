package com.notify.controller;


import com.notify.model.Event;
import com.notify.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event publishEvent(@RequestBody PublishEventRequest request) {
        return eventService.publishEvent(request.topic(), request.payload());
    }

    @GetMapping
    public List<Event> listEvents(@RequestParam(required = false) String topic) {
        return eventService.listEvents(topic);
    }

    record PublishEventRequest(String topic, Map<String, Object> payload) {}
}