package com.example.apigateway.discovery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class ServiceDiscoveryClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${service.discovery.url:http://service-discovery:8761}")
    private String discoveryServiceUrl;

    public ServiceDiscoveryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();

        // Отладочная печать
        System.out.println("🔧 ServiceDiscoveryClient инициализирован с URL: " + discoveryServiceUrl);
    }

    public String getServiceUrl(String serviceName) {
        try {
            String url = discoveryServiceUrl + "/discovery/services";
            System.out.println("🔍 Запрос к Service Discovery: " + url);

            String jsonResponse = restTemplate.getForObject(url, String.class);

            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode serviceArray = root.get(serviceName);

            if (serviceArray != null && serviceArray.isArray() && serviceArray.size() > 0) {
                JsonNode instance = serviceArray.get(0);
                String host = instance.get("host").asText();
                int port = instance.get("port").asInt();

                String serviceUrl = "http://" + host + ":" + port;
                System.out.println("✅ Resolved " + serviceName + " -> " + serviceUrl);
                return serviceUrl;
            }

            throw new RuntimeException("Service not found: " + serviceName);

        } catch (Exception e) {
            System.err.println("❌ ServiceDiscovery ошибка для сервиса " + serviceName + ": " + e.getMessage());
            throw new RuntimeException("Не получилось получить URL из сервиса: " + serviceName, e);
        }
    }

    public String getRegisteredServices() {
        try {
            String url = discoveryServiceUrl + "/discovery/services";
            String jsonResponse = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(jsonResponse);
            return root.fieldNames().toString();
        } catch (Exception e) {
            return "Не получилось извлечь сервис: " + e.getMessage();
        }
    }

    // Геттер для отладки
    public String getDiscoveryServiceUrl() {
        return discoveryServiceUrl;
    }
}