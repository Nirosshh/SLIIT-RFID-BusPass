package com.example.demo.Mqtt;

import com.example.demo.Mqtt_student_Service.StudentService;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * TestController.java — MQTT REST Bridge Controller
 *
 * This controller sits at the intersection of the REST API and MQTT worlds.
 * It receives an RFID-triggered HTTP request, fetches the student's pass data
 * from the database, formats it, and publishes it back to the IoT device via MQTT.
 *
 * Workflow triggered by an RFID card scan:
 *   IoT Device scans card
 *     → publishes UID to MQTT broker ("ttestout")
 *       → PushCallback receives it
 *         → UseRunnable calls GET /publishTopic/{studentId}
 *           → THIS CONTROLLER fetches student, formats data
 *             → publishes pass details back via MQTT ("ttestin")
 *               → IoT Device displays student pass info
 *
 * Data Format Published Back to IoT Device:
 *   First publish:  "ok"  → tells device the card is valid and data is coming
 *   Second publish: pipe-delimited personal info (name, age, role, details)
 *   Third publish:  pipe-delimited route info (rute1, rute2, rute3)
 *
 *   Example: "John|25|Student|Active" then "Route1|Route2|Route3"
 *
 * If the card ID is not found in the database:
 *   Publishes "!ok" → tells device the card is invalid/unregistered
 *
 * @author  EN19361932 — Niroshan S
 * @project RFID-Based Bus and Train Pass System
 */
@RestController
@RequestMapping("/")
public class TestController {

    /** MQTT client for publishing responses back to the IoT device */
    @Autowired
    private MqttPushClient mqttPushClient;

    /** Service for looking up student records in the MySQL database */
    @Autowired
    private StudentService studentService;

    /** Temporary storage for JSON field keys parsed from student data */
    String[] strArray1 = new String[8];

    /** Temporary storage for JSON field values parsed from student data */
    String[] strArray2 = new String[8];

    // -------------------------------------------------------------------------
    // GET /publishTopic/{data} — Core RFID validation and pass dispatch
    // -------------------------------------------------------------------------

    /**
     * Receives a student ID (from an RFID card scan), fetches their pass details
     * from the database, formats the data, and publishes it back to the IoT device.
     *
     * Called internally by UseRunnable via HTTP GET request.
     *
     * Response to IoT Device (published to "ttestin" topic):
     *   Step 1: "!ok"           — if card/student not found
     *   Step 1: "ok"            — if student found (valid pass)
     *   Step 2 (2s later):      — personal info as pipe-delimited string
     *   Step 3 (2s later):      — route info as pipe-delimited string
     *
     * @param data     the student ID extracted from the RFID card UID
     * @throws JsonProcessingException if student JSON cannot be parsed
     * @throws InterruptedException    if thread sleep is interrupted
     */
    @RequestMapping("/publishTopic/{data}")
    public void publishTopic2(@PathVariable("data") String data)
            throws JsonProcessingException, InterruptedException {

        String topicString = "ttestin";     // Topic the IoT device subscribes to

        // Arrays to hold split student data for MQTT publishing
        String[] strArray3 = new String[4]; // Personal info: name, age, role, details
        String[] strArray4 = new String[3]; // Route info: rute1, rute2, rute3

        // Convert Optional<Student> to JSON string using Gson
        Gson gson = new Gson();
        String studentData = gson.toJson(studentService.getStudentInfoById(data));

        switch (studentData) {

            case "{}":
                // Empty JSON = student not found — card is not registered/valid
                System.out.println("Not Valid — card not found in database");
                mqttPushClient.publish(0, false, topicString, "!ok");
                break;

            default:
                // Student found — parse JSON and send pass details to IoT device
                System.out.println("Student found: " + studentData);

                // Step 1: Parse the full student JSON into key-value arrays
                parse(studentData);

                // Step 2: Parse the nested first field (student ID object)
                parse(strArray2[0]);

                // Step 3: Extract personal info fields (indices 1-4)
                for (int k = 1; k < 5; k++) {
                    strArray3[k - 1] = strArray2[k];    // name, age, role, details
                }

                // Step 4: Extract route info fields (indices 5-7)
                for (int k = 5; k < 8; k++) {
                    strArray4[k - 5] = strArray2[k];    // rute1, rute2, rute3
                }

                // Step 5: Convert arrays to pipe-delimited strings for MQTT
                String data1 = toCSV(strArray3);
                String data2 = toCSV(strArray4);

                // Step 6: Remove any JSON quote characters from the values
                String target1 = data1.copyValueOf("\"".toCharArray());
                data1 = data1.replace(target1, "");
                String target2 = data2.copyValueOf("\"".toCharArray());
                data2 = data2.replace(target2, "");

                System.out.println("Personal info: " + data1);
                System.out.println("Route info:    " + data2);

                // Step 7: Publish in sequence with 2-second delays
                // IoT device needs time to process each message before the next arrives
                mqttPushClient.publish(0, false, topicString, "ok");        // Signal: valid card
                TimeUnit.MILLISECONDS.sleep(2000);                          // Wait 2 seconds
                mqttPushClient.publish(0, false, topicString, data1);       // Personal info
                TimeUnit.MILLISECONDS.sleep(2000);                          // Wait 2 seconds
                mqttPushClient.publish(0, false, topicString, data2);       // Route info
        }

        // Clear all temporary arrays after processing to avoid stale data on next scan
        for (int b = 0; b < 4; b++) strArray3[b] = null;
        for (int b = 0; b < 3; b++) strArray4[b] = null;
        for (int j = 0; j < 8; j++) { strArray1[j] = null; strArray2[j] = null; }
    }

    // -------------------------------------------------------------------------
    // parse() — JSON field extractor
    // -------------------------------------------------------------------------

    /**
     * Parses a JSON string and stores all field keys and values into
     * strArray1 (keys) and strArray2 (values) for sequential access.
     *
     * Example input:  {"name":"John","age":"20","role":"Student"}
     * After parse:    strArray1 = ["name","age","role"]
     *                 strArray2 = ["John","20","Student"]
     *
     * @param json the JSON string to parse (student object from database)
     * @throws JsonProcessingException if the JSON is malformed
     */
    public void parse(String json) throws JsonProcessingException {
        JsonFactory factory = new JsonFactory();
        ObjectMapper mapper = new ObjectMapper(factory);
        JsonNode rootNode = mapper.readTree(json);

        Iterator<Map.Entry<String, JsonNode>> fieldsIterator = rootNode.fields();
        int i = 0;
        while (fieldsIterator.hasNext()) {
            Map.Entry<String, JsonNode> field = fieldsIterator.next();
            strArray1[i] = field.getKey().toString();       // Store field key (column name)
            strArray2[i] = field.getValue().toString();     // Store field value
            i++;
        }
    }

    // -------------------------------------------------------------------------
    // toCSV() — Array to pipe-delimited string
    // -------------------------------------------------------------------------

    /**
     * Converts a String array into a pipe-delimited string for MQTT publishing.
     * Pipe (|) is used as delimiter because it is unlikely to appear in student data.
     *
     * Example:  ["John", "25", "Student", "Active"] → "John|25|Student|Active"
     *
     * The IoT device (ESP32) reads this string and splits on "|" to display
     * each field on its screen or LCD.
     *
     * @param array the string array to convert
     * @return pipe-delimited string representation of the array
     */
    public String toCSV(String[] array) {
        String result = "";
        if (array.length > 0) {
            StringBuilder sb = new StringBuilder();
            for (String s : array) {
                sb.append(s).append("|");
            }
            result = sb.deleteCharAt(sb.length() - 1).toString();  // Remove trailing "|"
        }
        return result;
    }
}
