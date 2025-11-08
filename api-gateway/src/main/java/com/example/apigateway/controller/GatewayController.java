package com.example.apigateway.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class GatewayController {

    private final RestTemplate restTemplate;

    public GatewayController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @RequestMapping("/api/users/**")
    public ResponseEntity<?> routeToUserService(HttpServletRequest request) {
        return routeRequest(request, "user-service", 8081);
    }

    @RequestMapping("/api/notifications/**")
    public ResponseEntity<?> routeToNotificationService(HttpServletRequest request) {
        return routeRequest(request, "notification-service", 8082);
    }

    private ResponseEntity<?> routeRequest(HttpServletRequest request, String serviceName, int port) {
        try {
            String baseUrl = "http://" + serviceName + ":" + port;
            String requestUri = request.getRequestURI();

            String path = "";
            if (serviceName.equals("user-service")) {
                path = requestUri.replace("/api/users", "");
            } else {
                path = requestUri.replace("/api/notifications", "");
            }

            String targetUrl = baseUrl + path;

            System.out.println("🚀 Gateway routing: " + requestUri + " -> " + targetUrl);

            HttpMethod method = HttpMethod.valueOf(request.getMethod());
            HttpHeaders headers = new HttpHeaders();

            // Копируем заголовки
            java.util.Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                headers.add(headerName, request.getHeader(headerName));
            }

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(targetUrl, method, entity, String.class);
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Gateway error: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    public String health() {
        return "Custom Gateway is working!";
    }

    @GetMapping("/test")
    public String test() {
        return "Custom Gateway test endpoint";
    }
}