package com.merostore.controller;

import com.merostore.service.KhaltiService;
import com.merostore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class KhaltiWebhookController {

    private final KhaltiService khaltiService;
    private final OrderService orderService;

    @Autowired
    public KhaltiWebhookController(KhaltiService khaltiService, OrderService orderService) {
        this.khaltiService = khaltiService;
        this.orderService = orderService;
    }

    /**
     * Endpoint to handle Khalti payment webhook
     * Khalti will POST token and amount after successful payment
     */
    @PostMapping("/khalti")
    public ResponseEntity<?> handleKhaltiWebhook(@RequestBody Map<String, Object> payload) {
        try {
            String token = (String) payload.get("token");
            Long amount = Long.parseLong(payload.get("amount").toString()); // in paisa

            Map<String,Object> result = khaltiService.verifyPayment(token, amount);
            boolean isValid = "success".equals(result.get("status"));


            if (isValid) {
                // TODO: update order status to "paid" in your DB
                String orderIdStr = (String) payload.get("orderId"); // Optional: if you pass orderId
                if (orderIdStr != null) {
                    Long orderId = Long.parseLong(orderIdStr);
                    orderService.finalizeOrderPayment(orderId, token, "succeeded", amount);
                }

                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Payment verified successfully"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "failed",
                        "message", "Payment verification failed"
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "Internal server error"
            ));
        }
    }
}
