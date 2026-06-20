package com.matrimony.payment_service.service;

import com.matrimony.payment_service.entity.Subscription;
import com.matrimony.payment_service.repository.SubscriptionRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Autowired
    private SubscriptionRepository repository;

    public String createOrder(String username, int amount) throws RazorpayException {
        log.info("Creating Razorpay order for user: {} | Amount: {} INR", username, amount);

        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount * 100); 
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_" + username + "_" + System.currentTimeMillis());

        Order order = client.orders.create(orderRequest);
        String orderId = order.get("id").toString();

        log.info("Razorpay order created: {} for user: {}", orderId, username);

      
        Subscription sub = new Subscription(username, orderId, "PREMIUM", false, null);
        repository.save(sub);

        return order.toString();
    }

    public String verifyPayment(Map<String, String> response) {
        String orderId = response.get("razorpay_order_id");
        log.info("Verifying payment for Razorpay order: {}", orderId);

        return repository.findByRazorpayOrderId(orderId).map(sub -> {
            sub.setActive(true);
            sub.setExpiryDate(LocalDate.now().plusMonths(1));
            repository.save(sub);
            log.info("Subscription activated for user: {} | Expires: {}", sub.getUsername(), sub.getExpiryDate());
            return "SUCCESS";
        }).orElseGet(() -> {
            log.warn("Payment verification failed — order not found: {}", orderId);
            return "FAILURE";
        });
    }

  
    public boolean getSubscriptionStatus(String username) {
        boolean isActive = repository.findByUsername(username)
                .stream()
                .anyMatch(Subscription::isActive);
        log.info("Subscription status for user {}: {}", username, isActive);
        return isActive;
    }
}