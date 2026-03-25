package com.example.demo.Mqtt;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * PushCallback.java — MQTT Message Event Handler
 *
 * This is the core processing class of the RFID Bus/Train Pass System.
 * It implements MqttCallback to handle three key MQTT events:
 *   1. connectionLost()    — handles broker disconnection with auto-reconnect
 *   2. messageArrived()    — processes incoming RFID card scan events (MAIN LOGIC)
 *   3. deliveryComplete()  — confirms successful message delivery
 *
 * When an RFID Card is Scanned:
 *   - The IoT device (ESP32) reads the card UID (e.g., "E4 A7 A4 2A")
 *   - Publishes the UID string to the "ttestout" MQTT topic
 *   - This class receives it in messageArrived()
 *   - Matches the UID to a known student ID using switch-case
 *   - Spawns a new thread (UseRunnable) to call the REST API
 *   - REST API looks up student and publishes pass details back to IoT device
 *
 * Known RFID Card UIDs (registered in the system):
 *   "E4 A7 A4 2A"  → Student ID "id1"
 *   "D7 9D 80 19"  → Student ID "id"
 *   (any other)    → Treated as unknown / direct lookup
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@Component
public class PushCallback implements MqttCallback {

    private static final Logger logger = LoggerFactory.getLogger(MqttPushClient.class);

    /** MqttConfig used to re-establish connection if broker connection is lost */
    @Autowired
    private MqttConfig mqttConfig;

    private static MqttClient client;

    // -------------------------------------------------------------------------
    // connectionLost() — Handle broker disconnection
    // -------------------------------------------------------------------------

    /**
     * Called automatically when the connection to the MQTT broker is lost.
     * Attempts to reconnect by calling getMqttPushClient() which re-runs
     * the full connection and subscription setup.
     *
     * This is important for a deployed IoT system where network interruptions
     * could cause the service to miss RFID scan events.
     *
     * @param throwable the cause of the connection loss
     */
    @Override
    public void connectionLost(Throwable throwable) {
        logger.info("MQTT connection lost — attempting reconnect...");
        if (null != client) {
            mqttConfig.getMqttPushClient();    // Re-connect and re-subscribe
        }
    }

    // -------------------------------------------------------------------------
    // messageArrived() — Core RFID card processing logic
    // -------------------------------------------------------------------------

    /**
     * Called when an RFID card scan message is received on the subscribed topic.
     * This is the main entry point for the pass validation workflow.
     *
     * Message format: RFID card UID as a hex string, e.g., "E4 A7 A4 2A"
     *
     * Processing flow:
     *   1. Receive RFID UID string from IoT device via MQTT
     *   2. Match UID to a student database ID using switch-case
     *   3. Spawn a new thread (UseRunnable) to call the REST API asynchronously
     *   4. UseRunnable calls GET /publishTopic/{studentId}
     *   5. TestController fetches student data and publishes it back via MQTT
     *   6. ESP32 receives student pass info and displays it
     *
     * Threading: Each RFID scan spawns a separate thread to avoid blocking
     * the MQTT message processing loop.
     *
     * @param topic       the MQTT topic the message arrived on
     * @param mqttMessage the received MQTT message containing the RFID UID
     */
    @Override
    public void messageArrived(String topic, MqttMessage mqttMessage) throws Exception {
        System.out.println("\n");
        logger.info("Received message on topic: " + topic);
        logger.info("QoS: " + mqttMessage.getQos());
        logger.info("Payload: " + new String(mqttMessage.getPayload()));

        // Convert raw message bytes to string — this is the RFID card UID
        String text = new String(mqttMessage.getPayload());

        // Map RFID card UID to student database ID
        // Each physical RFID card has a unique UID burned into it at manufacture
        switch (text) {

            case "E4 A7 A4 2A":
                // Card 1 — registered to student with ID "id1"
                UseRunnable useRunnable1 = new UseRunnable("id1");
                Thread thread = new Thread(useRunnable1);
                thread.start();     // Start async REST API call
                break;

            case "D7 9D 80 19":
                // Card 2 — registered to student with ID "id"
                UseRunnable useRunnable2 = new UseRunnable("id");
                Thread thread2 = new Thread(useRunnable2);
                thread2.start();
                break;

            default:
                // Unknown card UID — attempt direct lookup using the raw UID as ID
                // This handles any card not explicitly registered above
                UseRunnable useRunnable3 = new UseRunnable(text);
                Thread thread3 = new Thread(useRunnable3);
                thread3.start();
        }
    }

    // -------------------------------------------------------------------------
    // deliveryComplete() — Confirm published message delivery
    // -------------------------------------------------------------------------

    /**
     * Called when a message published by this client has been successfully delivered.
     * Used to confirm that student pass details were sent back to the IoT device.
     *
     * @param iMqttDeliveryToken delivery confirmation token
     */
    @Override
    public void deliveryComplete(IMqttDeliveryToken iMqttDeliveryToken) {
        logger.info("Message delivery complete: " + iMqttDeliveryToken.isComplete());
    }
}
