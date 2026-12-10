package com.example.nonprofit;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class InfraiClient {
    // account.autorecharge.configure is the account control used by this client.
    private final String key;
    private final String baseUrl;
    private final HttpClient http;

    public InfraiClient(String key, String baseUrl) {
        this.key = key;
        this.baseUrl = baseUrl;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String configureAutorecharge(double triggerBalance, double rechargeAmount)
            throws IOException, InterruptedException, InfraiException {
        String body = "{\"trigger_balance\":" + triggerBalance + ",\"recharge_amount\":" + rechargeAmount + "}";
        return request("PUT", "/v1/account/autorecharge/configure", body);
    }

    public String sendEmail(String to, String subject, String body)
            throws IOException, InterruptedException, InfraiException {
        String json = "{\"to\":\"" + escape(to) + "\",\"subject\":\"" + escape(subject)
                + "\",\"body\":\"" + escape(body) + "\"}";
        return request("POST", "/v1/email/send", json);
    }

    private String request(String method, String path, String body)
            throws IOException, InterruptedException, InfraiException {
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (!isOk(envelope)) throw new InfraiException(error(envelope, response.statusCode()));
            if (response.statusCode() != 429) return envelope;
            long wait = retryAfter(response, attempt);
            Thread.sleep(wait);
        }
        throw new InfraiException("request retry budget exhausted");
    }

    private static boolean isOk(String json) { return json.contains("\"ok\":true") || json.contains("\"ok\": true"); }
    private static String error(String json, int status) {
        Matcher m = Pattern.compile("\\\"code\\\"\\s*:\\s*\\\"([^\\\"]+)").matcher(json);
        return "Infrai response " + status + ": " + (m.find() ? m.group(1) : "request rejected");
    }
    private static long retryAfter(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(v -> Long.parseLong(v) * 1000L)
                .orElse(250L * (1L << attempt));
    }
    private static String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
