package com.example.demo.Mqtt;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * MqttPushClient.java — MQTT Client Manager
 *
 * Manages the connection to the MQTT broker and provides methods to
 * publish messages and subscribe to topics.
 *
 * In the RFID Bus/Train Pass System flow:
 *   1. Student taps RFID card on IoT device (ESP32)
 *   2. ESP32 reads card UID and publishes it to "ttestout" topic
 *   3. This client (subscribed to "ttestout") receives the UID
 *   4. PushCallback processes the UID → calls REST endpoint → fetches student data
 *   5. This client publishes the student's pass details back to "ttestin"
 *   6. ESP32 (subscribed to "ttestin") receives and displays pass info
 *
 * Uses Eclipse Paho MQTT library for Java.
 * Broker: test.mosquitto.org (public test MQTT broker — no auth required)
 */
@Component
public class MqttPushClient {

    private static final Logger logger = LoggerFactory.getLogger(MqttPushClient.class);

    /** Callback handler — processes incoming messages from the IoT device */
    @Autowired
    private PushCallback pushCallback;

    /**
     * Singleton MQTT client instance — shared across publish/subscribe operations.
     * Static so it persists across multiple method calls.
     */
    private static MqttClient client;

    private static MqttClient getClient() { return client; }
    private static void setClient(MqttClient client) { MqttPushClient.client = client; }

    // -------------------------------------------------------------------------
    // connect() — Establish connection to MQTT broker
    // -------------------------------------------------------------------------

    /**
     * Connects to the MQTT broker with the provided credentials and settings.
     * Uses MemoryPersistence — messages are kept in RAM (not persisted to disk).
     * Called once on application startup by MqttConfig.
     *
     * @param host      full broker URL, e.g., "tcp://test.mosquitto.org:1883"
     * @param clientID  unique identifier for this client connection
     * @param username  broker username (empty for anonymous connections)
     * @param password  broker password (empty for anonymous connections)
     * @param timeout   connection timeout in seconds
     * @param keepalive interval in seconds to send keepalive ping to broker
     */
    public void connect(String host, String clientID, String username, String password,
                        int timeout, int keepalive) {
        MqttClient client;
        try {
            // Create the MQTT client with in-memory message persistence
            client = new MqttClient(host, clientID, new MemoryPersistence());

            // Configure connection options
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);              // Don't retain session state on reconnect
            options.setUserName(username);
            options.setPassword(password.toCharArray());
            options.setConnectionTimeout(timeout);
            options.setKeepAliveInterval(keepalive);

            MqttPushClient.setClient(client);

            try {
                // Register the callback handler for incoming messages and connection events
                client.setCallback(pushCallback);
                client.connect(options);                // Connect to broker
                logger.info("Connected to MQTT broker: " + host);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // publish() — Send a message to a topic
    // -------------------------------------------------------------------------

    /**
     * Publishes a message to the specified MQTT topic.
     * Used to send student pass details back to the IoT device after
     * an RFID card is scanned and verified.
     *
     * @param qos         Quality of Service level:
     *                    0 = at most once (fire and forget)
     *                    1 = at least once (acknowledged delivery)
     *                    2 = exactly once (guaranteed single delivery)
     * @param retained    true = broker retains last message for new subscribers
     * @param topic       the MQTT topic to publish to (e.g., "ttestin")
     * @param pushMessage the message payload (e.g., student pass details as pipe-delimited string)
     */
    public void publish(int qos, boolean retained, String topic, String pushMessage) {
        MqttMessage message = new MqttMessage();
        message.setQos(qos);
        message.setRetained(retained);
        message.setPayload(pushMessage.getBytes());     // Convert string to byte array for MQTT

        MqttTopic mTopic = MqttPushClient.getClient().getTopic(topic);
        if (null == mTopic) {
            logger.error("topic not exist");
        }

        MqttDeliveryToken token;
        try {
            token = mTopic.publish(message);
            token.waitForCompletion();                  // Block until message delivery is confirmed
        } catch (MqttPersistenceException e) {
            e.printStackTrace();
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // subscribe() — Listen to a topic for incoming messages
    // -------------------------------------------------------------------------

    /**
     * Subscribes to an MQTT topic to receive messages from the IoT device.
     * Called on startup to listen for RFID card scan events on "ttestout".
     * When a message arrives, PushCallback.messageArrived() is triggered.
     *
     * @param topic the MQTT topic to subscribe to (e.g., "ttestout")
     * @param qos   Quality of Service level for the subscription
     */
    public void subscribe(String topic, int qos) {
        logger.info("Start subscribing to topic: " + topic);
        try {
            MqttPushClient.getClient().subscribe(topic, qos);
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }
}
