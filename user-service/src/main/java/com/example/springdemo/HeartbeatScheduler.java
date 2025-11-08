package com.example.springdemo;

import com.example.springdemo.config.ConfigClient;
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

            // Получаем порт из конфига
            int port = configClient.getIntProperty("server.port");

            ServiceInstance instance = new ServiceInstance(
                    "user-service",
                    "user-service",  // ← имя контейнера
                    port
            );

            //  используем правильный URL
            String discoveryUrl = "http://service-discovery:8761";
            String url = discoveryUrl + "/discovery/heartbeat";

            System.out.println("🔍 Heartbeat URL: " + url);

            restTemplate.postForObject(url, instance, String.class);
            System.out.println("✅ User Service heartbeat отправлен");

        } catch (Exception e) {
            System.err.println("❌ User Service heartbeat ошибка: " + e.getMessage());
        }
    }
}