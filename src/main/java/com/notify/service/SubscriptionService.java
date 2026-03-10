package com.notify.service;

import com.notify.model.Subscription;
import com.notify.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public Subscription createSubscription(String topic, String webhookUrl) {
        Subscription sub = Subscription.builder()
                .id(UUID.randomUUID().toString())
                .topic(topic)
                .webhookUrl(webhookUrl)
                .createdAt(Instant.now())
                .build();

        return subscriptionRepository.save(sub);
    }

    public List<Subscription> listSubscriptions(String topic) {
        if (topic != null) {
            return subscriptionRepository.findByTopic(topic);
        }
        return subscriptionRepository.findAll();
    }

    public void deleteSubscription(String id) {
        if (!subscriptionRepository.existsById(id)) {
            throw new RuntimeException("Subscription not found: " + id);
        }
        subscriptionRepository.deleteById(id);
    }
}