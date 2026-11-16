package com.shopsphere.notification;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class NotificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }
}

@RestController
class NotificationController {
    static final List<String> RECEIVED = new CopyOnWriteArrayList<>();

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "healthy", "service", "notification-service");
    }

    @GetMapping("/api/v1/notifications")
    List<String> list() {
        return List.copyOf(RECEIVED);
    }
}
