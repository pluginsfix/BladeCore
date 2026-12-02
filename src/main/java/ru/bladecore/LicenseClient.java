package ru.bladecore;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;

public final class LicenseClient {

    private static final String API_URL = "http://31.77.232.147:8080/api/verify";
    private static final String HMAC_SECRET = "BladeCore_HMAC_9f4a8c2e7b1d6035a8c4e2f190b7d3a6";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private LicenseClient() {
    }

    public record VerifyResult(boolean valid, String message) {
    }

    public static VerifyResult verify(String pluginName, String key, int port) {
        try {
            long timestamp = System.currentTimeMillis() / 1000L;

            JsonObject payload = new JsonObject();
            payload.addProperty("key", key);
            payload.addProperty("plugin", pluginName);
            payload.addProperty("port", port);
            payload.addProperty("timestamp", timestamp);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                return new VerifyResult(false, "Сервер лицензий вернул код " + response.statusCode());
            }

            @SuppressWarnings("deprecation")
            JsonObject json = new JsonParser().parse(response.body()).getAsJsonObject();
            boolean valid = json.has("valid") && json.get("valid").getAsBoolean();
            String message = json.has("message") ? json.get("message").getAsString() : "Неизвестная ошибка";
            String signature = json.has("signature") ? json.get("signature").getAsString() : "";

            String expectedData = valid + ":" + key + ":" + pluginName + ":" + timestamp;
            String expectedSig = hmacSha256(expectedData, HMAC_SECRET);

            if (!MessageDigest.isEqual(
                    expectedSig.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8))) {
                return new VerifyResult(false, "Неверная подпись ответа сервера лицензий!");
            }

            return new VerifyResult(valid, message);
        } catch (Exception e) {
            return new VerifyResult(false, "Не удалось связаться с сервером лицензий: " + e.getMessage());
        }
    }

    private static String hmacSha256(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
