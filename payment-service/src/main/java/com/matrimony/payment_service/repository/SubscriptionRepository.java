package com.matrimony.payment_service.repository;

import com.matrimony.payment_service.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUsername(String username);
    Optional<Subscription> findByRazorpayOrderId(String razorpayOrderId);
}