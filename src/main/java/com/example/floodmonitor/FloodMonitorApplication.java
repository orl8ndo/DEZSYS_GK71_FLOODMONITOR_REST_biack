package com.example.floodmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Flood Monitor REST API",
        version = "v1",
        description = "REST API für Hochwassermessstationen mit JSON- und XML-Unterstützung."))
public class FloodMonitorApplication {
    public static void main(String[] args) {
        SpringApplication.run(FloodMonitorApplication.class, args);
    }
}
