package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DemoApplication.java — MQTT Service Entry Point
 *
 * Launches the MQTT Service for the RFID Bus/Train Pass System.
 * On startup this service:
 *   1. Connects to the MQTT broker (test.mosquitto.org:1883)
 *   2. Subscribes to "ttestout" — the topic the IoT device publishes to
 *   3. Waits for RFID card scan events
 *   4. For each scan: fetches student data from MySQL
 *   5. Publishes student pass details back to "ttestin" for the IoT device
 *
 * Run this service alongside the UI Service (port 8080) for the full system.
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@SpringBootApplication
public class DemoApplication {

    /**
     * Main entry point — starts embedded Tomcat, initialises Spring context,
     * and triggers MqttConfig @Bean which connects to the MQTT broker.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
