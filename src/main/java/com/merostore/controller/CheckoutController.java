package com.merostore.controller;

import com.merostore.service.KhaltiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final KhaltiService khaltiService;

    @Autowired
    public CheckoutController(KhaltiService khaltiService) {
        this.khaltiService = khaltiService;
    }

    /**
     * Endpoint to verify a Khalti payment
//     * @param payload JSON containing token and amount in paisa
     */
    @PostMapping("/khalti/verify")
    public ResponseEntity<?> verifyKhaltiPayment(@RequestBody Map<String, Object> payload) {
        try {
            String token = (String) payload.get("token");
            Long amount = Long.parseLong(payload.get("amount").toString()); // amount in paisa

            // Call Khalti service
            Map<String, Object> result = khaltiService.verifyPayment(token, amount);

            // Check if the payment was successful
            boolean isValid = "Completed".equalsIgnoreCase((String) result.get("state"));

            if (isValid) {
                // TODO: update order status to "paid" in your DB
                return ResponseEntity.ok(Map.of("status", "success", "message", "Payment verified successfully"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "Payment verification failed"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("status", "error", "message", "Internal server error"));
        }
    }

}
