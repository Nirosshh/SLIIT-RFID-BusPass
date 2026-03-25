package com.example.demo.Mqtt;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UseRunnable.java — Async HTTP Bridge (MQTT → REST)
 *
 * Runs on a separate thread to make an HTTP GET request to the local
 * REST API endpoint, bridging the MQTT message processing world with
 * the Spring REST controller.
 *
 * Why a separate thread?
 *   MQTT message processing in PushCallback must not be blocked.
 *   Making an HTTP call (which may take time) inside the MQTT callback
 *   would delay processing of subsequent RFID scan events.
 *   By spawning a new thread per scan, each RFID event is handled independently.
 *
 * Flow:
 *   PushCallback.messageArrived() receives RFID UID
 *     → creates UseRunnable(studentId)
 *       → new Thread(useRunnable).start()
 *         → this.run() calls GET http://localhost:8080/publishTopic/{studentId}
 *           → TestController fetches student and publishes back via MQTT
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
public class UseRunnable implements Runnable {

    /** The student ID or RFID UID to look up via the REST API */
    String text;

    /**
     * Constructor — stores the student ID/RFID UID for use when the thread runs.
     *
     * @param text the student ID mapped from the scanned RFID card UID
     */
    public UseRunnable(String text) {
        this.text = text;
    }

    // -------------------------------------------------------------------------
    // run() — Executes when the thread starts
    // -------------------------------------------------------------------------

    /**
     * Makes an HTTP GET request to the local REST endpoint to trigger
     * the student pass lookup and MQTT publish-back sequence.
     *
     * URL called: http://localhost:8080/publishTopic/{studentId}
     *
     * The REST API (TestController) handles the full response flow:
     *   1. Looks up student in database
     *   2. Formats pass details as pipe-delimited string
     *   3. Publishes "ok" / pass data / route data back to IoT device via MQTT
     *
     * Errors are logged but do not crash the application — a failed lookup
     * simply means the IoT device receives no response for that card scan.
     */
    @Override
    public void run() {
        final Logger logger = LoggerFactory.getLogger(MqttPushClient.class);
        try {
            // Build the REST API URL with the student ID as path variable
            URL urlForGetRequest = new URL("http://localhost:8080/publishTopic/" + text);

            // Open HTTP connection
            HttpURLConnection connection = (HttpURLConnection) urlForGetRequest.openConnection();
            connection.setRequestMethod("GET");

            // Read the response (not used here, but required to complete the HTTP handshake)
            String readLine = null;
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer response = new StringBuffer();
            while ((readLine = in.readLine()) != null) {
                response.append(readLine);
            }
            in.close();

            connection.disconnect();    // Clean up the connection

        } catch (Exception e) {
            // Log any error (e.g., student not found, network issue)
            logger.info("Error during REST call: " + e.getCause().toString());
        }
    }
}
