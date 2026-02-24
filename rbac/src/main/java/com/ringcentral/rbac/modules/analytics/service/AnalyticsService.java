package com.ringcentral.rbac.modules.analytics.service;

import com.ringcentral.rbac.modules.analytics.entity.BurnoutRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AnalyticsService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String PYTHON_URL = "http://localhost:5000/predict";
    public Map<String, Object> getBurnoutRisk(BurnoutRequest data) {
        try {
            return restTemplate.postForObject(PYTHON_URL, data, Map.class);
        } catch (Exception e) {
            return Map.of("risk_score", 0.0, "status", "offline", "recommendation", "N/A");
        }
    }
}
