package com.merostore.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class KhaltiService {

    private final RestTemplate restTemplate;
    private final String secretKey;
    private final String VERIFY_URL = "https://khalti.com/api/v2/payment/verify/";

    public KhaltiService(RestTemplateBuilder builder, @Value("${khalti.secret-key}") String secretKey) {
        this.restTemplate = builder.build();
        this.secretKey = secretKey;
    }

    public Map<String,Object> verifyPayment(String token, Long amount) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Key " + secretKey);

        Map<String,Object> payload = new HashMap<>();
        payload.put("token", token);
        payload.put("amount", amount);

        HttpEntity<Map<String,Object>> request = new HttpEntity<>(payload, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(VERIFY_URL, request, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.getBody(), new TypeReference<Map<String,Object>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Khalti response", e);
        }
    }
}
