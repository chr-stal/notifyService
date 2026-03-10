package com.notify.repository;

import com.notify.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, String> {

    @Query("""
        SELECT d FROM Delivery d
        JOIN FETCH d.event
        JOIN FETCH d.subscription
        WHERE d.status = 'PENDING'
        ORDER BY d.lastAttemptedAt ASC NULLS FIRST
        """)
    List<Delivery> findPendingDeliveries();
}