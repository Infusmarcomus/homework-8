package com.example.notificationservice;

import com.example.notificationservice.config.ConfigClient;
import com.example.common.dto.ServiceInstance;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class HeartbeatScheduler {

    private final ConfigClient configClient;

    public HeartbeatScheduler(ConfigClient configClient) {
        this.configClient = configClient;
    }

    @Scheduled(fixedRate = 15000)
    public void sendHeartbeat() {
        try {
            RestTemplate restTemplate = new RestTemplate();

            int port = 8082;  // ← принудительно

            ServiceInstance instance = new ServiceInstance(
                    "notification-service",
                    "notification-service",
                    port
            );

            // ПРИНУДИТЕЛЬНО используем правильный URL
            String discoveryUrl = "http://service-discovery:8761";
            String url = discoveryUrl + "/discovery/heartbeat";

            System.out.println("🔍 Heartbeat URL: " + url);

            restTemplate.postForObject(url, instance, String.class);
            System.out.println("✅ Notification Service heartbeat отправлен");

        } catch (Exception e) {
            System.err.println("❌ Notification Service heartbeat ошибка: " + e.getMessage());
        }
    }
}