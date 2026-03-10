package com.notify.worker;

import com.notify.model.Delivery;
import com.notify.repository.DeliveryRepository;
import com.notify.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeliveryWorker {

    private final DeliveryRepository deliveryRepository;
    private final EventService eventService;

    private static final int MAX_ATTEMPTS = 5;
    private static final long[] BACKOFF_SECONDS = {2, 4, 8, 16, 32};

    private final RestClient restClient = RestClient.create();

    @Scheduled(fixedDelay = 2000)
    public void processDeliveries() {
        List<Delivery> pending = deliveryRepository.findPendingDeliveries();
        if (pending.isEmpty()) return;

        log.info("[worker] Processing {} pending deliveries", pending.size());

        for (Delivery delivery : pending) {
            if (!isReadyForRetry(delivery)) continue;
            attemptDelivery(delivery);
        }
    }

    private void attemptDelivery(Delivery delivery) {
        String webhookUrl = delivery.getSubscription().getWebhookUrl();
        String topic = delivery.getEvent().getTopic();
        Map<String, Object> payload = eventService.fromJson(delivery.getEvent().getPayload());

        try {
            restClient.post()
                    .uri(webhookUrl)
                    .body(Map.of("topic", topic, "payload", payload))
                    .retrieve()
                    .toBodilessEntity();

            delivery.setStatus(Delivery.DeliveryStatus.DELIVERED);
            delivery.setLastAttemptedAt(Instant.now());
            deliveryRepository.save(delivery);
            log.info("[worker] ✓ Delivered {} → {}", delivery.getId(), webhookUrl);

        } catch (Exception e) {
            int attempts = delivery.getAttempts() + 1;
            delivery.setAttempts(attempts);
            delivery.setLastAttemptedAt(Instant.now());

            if (attempts >= MAX_ATTEMPTS) {
                delivery.setStatus(Delivery.DeliveryStatus.FAILED);
                log.warn("[worker] ✗ Dead-lettered {} after {} attempts", delivery.getId(), attempts);
            } else {
                log.warn("[worker] ✗ Attempt {}/{} failed for {}: {}", attempts, MAX_ATTEMPTS, delivery.getId(), e.getMessage());
            }

            deliveryRepository.save(delivery);
        }
    }

    private boolean isReadyForRetry(Delivery delivery) {
        if (delivery.getLastAttemptedAt() == null) return true;

        int index = Math.min(delivery.getAttempts(), BACKOFF_SECONDS.length - 1);
        long elapsed = Duration.between(delivery.getLastAttemptedAt(), Instant.now()).toSeconds();
        return elapsed >= BACKOFF_SECONDS[index];
    }
}