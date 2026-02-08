package com.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarServiceApplication.class, args);
        System.out.println("🚗 Car Service Application Started Successfully!");
        System.out.println("🌐 API Base URL: http://localhost:8080/api");
        System.out.println("🔐 Login Endpoint: POST http://localhost:8080/api/auth/login");
        System.out.println("🗄️  H2 Console (dev): http://localhost:8080/api/h2-console");
        System.out.println("📊 Database URL: jdbc:h2:mem:car_service_db");
        System.out.println("👤 Username: sa | Password: (empty)");
    }
}