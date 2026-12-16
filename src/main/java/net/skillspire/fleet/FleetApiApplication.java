package net.skillspire.fleet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Run this class to start the app. Spring Boot then creates the beans and starts Tomcat on port 8080.
@SpringBootApplication
public class FleetApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FleetApiApplication.class, args);
    }
}
