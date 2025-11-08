package com.example.springdemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ConfigClient {

    @Value("${service.discovery.url:http://service-discovery:8761}")
    private String serviceDiscoveryUrl;

    @Value("${server.port:8081}")
    private int serverPort;

    public String getProperty(String key) {
        System.out.println("🔍 ConfigClient.getProperty('" + key + "') called");

        switch (key) {
            case "service.discovery.url":
                System.out.println("🔍 ConfigClient: возвращаем serviceDiscoveryUrl = " + serviceDiscoveryUrl);
                return serviceDiscoveryUrl;
            case "server.port":
                return String.valueOf(serverPort);
            case "service.name":
                return "user-service";
            default:
                return null;
        }
    }

    public int getIntProperty(String key) {
        String value = getProperty(key);
        return value != null ? Integer.parseInt(value) : 0;
    }

    public String getServiceDiscoveryUrl() {
        return serviceDiscoveryUrl;
    }
}