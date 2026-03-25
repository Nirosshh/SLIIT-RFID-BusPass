package com.example.demo.Mqtt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;

/**
 * MqttConfig.java — MQTT Connection Configuration
 *
 * Reads MQTT broker settings from application.yml and initialises the
 * MQTT client connection on application startup.
 *
 * In the RFID Bus/Train Pass System:
 *   - The IoT device (ESP32 + RFID reader) publishes card scan events
 *     to the MQTT broker on topic "ttestout"
 *   - This service subscribes to "ttestout", receives the RFID card ID,
 *     looks up the student in the database, and publishes pass details back
 *     to the IoT device on topic "ttestin"
 *
 * MQTT Broker: test.mosquitto.org (public test broker)
 *
 * Config values loaded from application.yml:
 *   mqtt.host-url      → broker address (e.g., tcp://test.mosquitto.org:1883)
 *   mqtt.client-id     → unique client identifier
 *   mqtt.username      → broker username (empty for public brokers)
 *   mqtt.password      → broker password (empty for public brokers)
 *   mqtt.default-topic → topic to subscribe to (ttestout)
 *   mqtt.timeout       → connection timeout in seconds
 *   mqtt.keepalive     → keepalive interval in seconds
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@Component
@ConfigurationProperties("mqtt")    // Binds all "mqtt.*" properties from application.yml
@Setter                             // Lombok: generates setters for all fields (needed for @ConfigurationProperties)
@Getter                             // Lombok: generates getters for all fields
public class MqttConfig {

    /** The MqttPushClient that manages the actual broker connection */
    @Autowired
    private MqttPushClient mqttPushClient;

    /** MQTT broker username (empty string for anonymous public brokers) */
    private String username;

    /** MQTT broker password (empty string for anonymous public brokers) */
    private String password;

    /** Full broker URL including protocol and port — e.g., tcp://test.mosquitto.org:1883 */
    private String hostUrl;

    /** Unique client ID for this connection — must be different for each connected client */
    private String clientID;

    /** Default topic to subscribe to — IoT device publishes RFID scan events here */
    private String defaultTopic;

    /** Connection timeout in seconds */
    private int timeout;

    /** Keepalive interval — how often to ping the broker to maintain the connection */
    private int keepalive;

    /**
     * Spring Bean initialisation — called automatically on startup.
     * Connects to the MQTT broker and subscribes to the default topic.
     *
     * QoS 2 = "Exactly once" delivery — ensures each RFID scan event
     * is processed exactly once (important for pass validation).
     *
     * @return the connected and subscribed MqttPushClient instance
     */
    @Bean
    public MqttPushClient getMqttPushClient() {
        // Log all connection settings at startup for debugging
        System.out.println("hostUrl: "  + hostUrl);
        System.out.println("clientID: " + clientID);
        System.out.println("username: " + username);
        System.out.println("password: " + password);
        System.out.println("timeout: "  + timeout);
        System.out.println("keepalive: "+ keepalive);

        // Establish connection to the MQTT broker
        mqttPushClient.connect(hostUrl, clientID, username, password, timeout, keepalive);

        // Subscribe to the topic where the IoT device publishes RFID card scan events
        // QoS 2 ensures no duplicate or missed messages
        mqttPushClient.subscribe(defaultTopic, 2);

        return mqttPushClient;
    }
}
