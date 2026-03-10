package com.notify.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notify.model.Delivery;
import com.notify.model.Event;
import com.notify.model.Subscription;
import com.notify.repository.DeliveryRepository;
import com.notify.repository.EventRepository;
import com.notify.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DeliveryRepository deliveryRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public Event publishEvent(String topic, Map<String, Object> payload) {
        String eventId = UUID.randomUUID().toString();
        String payloadJson = toJson(payload);

        // 1. Persist the event
        Event event = Event.builder()
                .id(eventId)
                .topic(topic)
                .payload(payloadJson)
                .createdAt(Instant.now())
                .build();
        eventRepository.save(event);

        // 2. Find all subscribers for this topic
        List<Subscription> subscribers = subscriptionRepository.findByTopic(topic);
        log.info("Publishing event [{}] to topic '{}' — {} subscriber(s)", eventId, topic, subscribers.size());

        // 3. Create a pending delivery for each subscriber
        for (Subscription sub : subscribers) {
            Delivery delivery = Delivery.builder()
                    .id(UUID.randomUUID().toString())
                    .event(event)
                    .subscription(sub)
                    .status(Delivery.DeliveryStatus.PENDING)
                    .attempts(0)
                    .build();
            deliveryRepository.save(delivery);
        }

        return event;
    }

    public List<Event> listEvents(String topic) {
        if (topic != null) {
            return eventRepository.findByTopicOrderByCreatedAtDesc(topic);
        }
        return eventRepository.findAllByOrderByCreatedAtDesc();
    }

    // ── Helpers ───────────────────────────────────────────────

    public String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
    }

    public Map<String, Object> fromJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize payload", e);
        }
    }
}