package com.example.demo.service;

import com.example.demo.util.TOTPUtil;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@Service
public class AngelOneService {

    private final RestTemplate restTemplate = new RestTemplate();

    private String jwtToken;
    private String refreshToken;
    private String feedToken;

    // 🔐 Config (move to properties later)
    private static final String API_KEY = "pzQDK7si";
    private static final String CLIENT_ID = "R832324";
    private static final String PIN = "1904";

    // =========================
    // 🔐 LOGIN
    // =========================
    public Map<String, Object> login(String totpValue) {

    Map<String, Object> result = new HashMap<>();

    try {
        String url = "https://apiconnect.angelone.in/rest/auth/angelbroking/user/v1/loginByPassword";

        HttpHeaders headers = buildHeaders(null);

        Map<String, Object> body = new HashMap<>();
        body.put("clientcode", CLIENT_ID);
        body.put("password", PIN);
        body.put("totp", totpValue);
        body.put("state", "live");

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response =
                restTemplate.exchange(url, HttpMethod.POST, request, Map.class);

        Map<String, Object> responseBody = response.getBody();

        if (responseBody != null && (Boolean) responseBody.get("status")) {

            Map<String, Object> data = (Map<String, Object>) responseBody.get("data");

            jwtToken = (String) data.get("jwtToken");
            refreshToken = (String) data.get("refreshToken");
            feedToken = (String) data.get("feedToken");

            result.put("status", "SUCCESS");
            result.put("jwtToken", jwtToken);
            result.put("refreshToken", refreshToken);
            result.put("feedToken", feedToken);

        } else {
            result.put("status", "FAILED");
            result.put("response", responseBody);
        }

    } catch (Exception e) {
        e.printStackTrace();
        result.put("status", "ERROR");
        result.put("message", e.getMessage());
    }

    return result;
}

    // =========================
    // 🔄 REFRESH TOKEN
    // =========================
    public String refreshToken() {

        try {
            if (jwtToken == null || refreshToken == null) {
                return "⚠️ Please login first!";
            }

            String url = "https://apiconnect.angelone.in/rest/auth/angelbroking/jwt/v1/generateTokens";

            HttpHeaders headers = buildHeaders(jwtToken);

            Map<String, Object> body = new HashMap<>();
            body.put("refreshToken", refreshToken);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response =
                    restTemplate.exchange(url, HttpMethod.POST, request, Map.class);

            return "";

        } catch (Exception e) {
            e.printStackTrace();
            return "Refresh Error: " + e.getMessage();
        }
    }

    // =========================
    // 🧱 COMMON HEADER BUILDER
    // =========================
    private HttpHeaders buildHeaders(String token) throws Exception {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", "application/json");
        headers.set("X-UserType", "USER");
        headers.set("X-SourceID", "WEB");
        headers.set("X-ClientLocalIP", getLocalIp());
        headers.set("X-ClientPublicIP", getPublicIp());
        headers.set("X-MACAddress", getMacAddress());
        headers.set("X-PrivateKey", API_KEY);

        if (token != null) {
            headers.set("Authorization", "Bearer " + token);
        }

        return headers;
    }

    // =========================
    // 🔁 COMMON RESPONSE HANDLER
    // =========================
    private Map<String, Object> handleAuthResponse(ResponseEntity<Map> response) {

        Map<String, Object> responseBody = response.getBody();

        if (responseBody != null && (Boolean) responseBody.get("status")) {

            Map<String, Object> data = (Map<String, Object>) responseBody.get("data");

            return data;
        }

        return responseBody;
    }

    // =========================
    // 🌐 UTIL METHODS
    // =========================

    private String getPublicIp() {
        try {
            return new BufferedReader(
                    new InputStreamReader(new URL("https://api.ipify.org").openStream())
            ).readLine();
        } catch (Exception e) {
            return "0.0.0.0";
        }
    }

    private String getLocalIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private String getMacAddress() {
        try {
            InetAddress ip = InetAddress.getLocalHost();
            NetworkInterface network = NetworkInterface.getByInetAddress(ip);

            byte[] mac = network.getHardwareAddress();

            StringBuilder macAddress = new StringBuilder();
            for (int i = 0; i < mac.length; i++) {
                macAddress.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
            }

            return macAddress.toString();

        } catch (Exception e) {
            return "00-00-00-00-00-00";
        }
    }

    // =========================
    // 📤 GETTERS
    // =========================

    public String getJwtToken() {
        return jwtToken;
    }

    public String getFeedToken() {
        return feedToken;
    }
}