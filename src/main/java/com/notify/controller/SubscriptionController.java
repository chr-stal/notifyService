package com.notify.controller;

import com.notify.model.Subscription;
import com.notify.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Subscription createSubscription(@RequestBody CreateSubscriptionRequest request) {
        return subscriptionService.createSubscription(request.topic(), request.webhookUrl());
    }

    @GetMapping
    public List<Subscription> listSubscriptions(@RequestParam(required = false) String topic) {
        return subscriptionService.listSubscriptions(topic);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubscription(@PathVariable String id) {
        subscriptionService.deleteSubscription(id);
    }

    record CreateSubscriptionRequest(String topic, String webhookUrl) {}
}