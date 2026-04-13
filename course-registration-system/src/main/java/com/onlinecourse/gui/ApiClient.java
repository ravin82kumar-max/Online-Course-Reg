package com.onlinecourse.gui;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api";
    private String authToken = null;

    public ApiClient() {
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public String getAuthToken() {
        return this.authToken;
    }

    public JSONObject login(String email, String password) throws Exception {
        String url = BASE_URL + "/auth/login";
        String jsonBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        return sendPost(url, jsonBody);
    }

    public JSONObject register(String firstName, String lastName, String username, String email, String password, String phoneNumber) throws Exception {
        String url = BASE_URL + "/auth/register";
        String jsonBody = String.format(
            "{\"firstName\":\"%s\",\"lastName\":\"%s\",\"username\":\"%s\",\"email\":\"%s\",\"password\":\"%s\",\"phoneNumber\":\"%s\",\"role\":\"STUDENT\"}",
            firstName, lastName, username, email, password, phoneNumber);
        return sendPost(url, jsonBody);
    }

    public JSONObject getAvailableCourses() throws Exception {
        String url = BASE_URL + "/courses/available";
        return sendGet(url);
    }

    public JSONObject searchCourses(String keyword) throws Exception {
        String url = BASE_URL + "/courses/search?keyword=" + keyword;
        return sendGet(url);
    }

    public JSONObject enrollCourse(Long studentId, Long courseId) throws Exception {
        String url = BASE_URL + "/enrollments/enroll?studentId=" + studentId + "&courseId=" + courseId;
        return sendPost(url, "");
    }



    public JSONObject getStudentEnrollments(Long studentId) throws Exception {
        String url = BASE_URL + "/enrollments/student/" + studentId;
        return sendGet(url);
    }

    private JSONObject sendGet(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Content-Type", "application/json");
        if (authToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + authToken);
        }

        int responseCode = conn.getResponseCode();
        String response = readResponse(conn);
        conn.disconnect();

        return new JSONObject(response);
    }

    private JSONObject sendPost(String urlString, String jsonBody) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        if (authToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + authToken);
        }

        if (!jsonBody.isEmpty()) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
        }

        int responseCode = conn.getResponseCode();
        String response = readResponse(conn);
        conn.disconnect();

        return new JSONObject(response);
    }

    private String readResponse(HttpURLConnection conn) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        return response.toString();
    }
}
