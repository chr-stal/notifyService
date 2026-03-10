package com.notify.repository;

import com.notify.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, String> {
    List<Event> findByTopicOrderByCreatedAtDesc(String topic);
    List<Event> findAllByOrderByCreatedAtDesc();
}