package com.example.notificationservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
public class ConfigClient {

    private final RestTemplate restTemplate = new RestTemplate();

    // Используем environment переменные с значениями по умолчанию
    @Value("${config.service.url:http://configs-service:8888}")
    private String configServiceUrl;

    @Value("${service.discovery.url:http://service-discovery:8761}")
    private String serviceDiscoveryUrl;

    @Value("${server.port:8082}")
    private int serverPort;

    @Value("${service.name:notification-service}")
    private String serviceName;

    private Map<String, Object> config;

    public Map<String, Object> getConfig() {
        if (config == null) {
            try {
                // Используем environment переменные вместо hardcoded значений
                String fullConfigUrl = configServiceUrl + "/config/" + serviceName;
                config = restTemplate.getForObject(fullConfigUrl, Map.class);
                System.out.println("⚙️ Загрузил конфиг из Config Service: " + fullConfigUrl);
            } catch (Exception e) {
                // Если Config Service недоступен - используем настройки из environment переменных
                System.err.println("❌ Не удалось загрузить конфиг из Config Service, использую настройки из environment: " + e.getMessage());
                config = Map.of(
                        "server.port", serverPort,
                        "service.discovery.url", serviceDiscoveryUrl,
                        "service.name", serviceName,
                        "kafka.bootstrap.servers", "kafka:9092",
                        "email.smtp.host", "smtp-server",
                        "email.smtp.port", "587"
                );
            }
        }
        return config;
    }

    public String getProperty(String key) {
        System.out.println("🔍 ConfigClient.getProperty('" + key + "') called");

        // СПЕЦИАЛЬНАЯ ПРОВЕРКА ДЛЯ service.discovery.url
        if ("service.discovery.url".equals(key)) {
            System.out.println("🔍 ConfigClient: возвращаем serviceDiscoveryUrl = " + serviceDiscoveryUrl);
            return serviceDiscoveryUrl;  // ← ВСЕГДА возвращаем из переменной окружения
        }

        Object value = getConfig().get(key);
        String result = value != null ? value.toString() : null;
        System.out.println("🔍 ConfigClient: значение для '" + key + "' = " + result);
        return result;
    }

    // Получить конкретную настройку как число
    public int getIntProperty(String key) {
        String value = getProperty(key);
        return value != null ? Integer.parseInt(value) : 0;
    }

    // Геттер для serviceDiscoveryUrl (может понадобиться для регистрации)
    public String getServiceDiscoveryUrl() {
        return serviceDiscoveryUrl;
    }

    // Геттер для serviceName
    public String getServiceName() {
        return serviceName;
    }
}