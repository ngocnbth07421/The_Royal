package util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.TreeMap;

public final class VnPayUtil {
    private VnPayUtil() {}

    public static String createPaymentUrl(String baseUrl, Map<String, String> parameters, String secret) {
        TreeMap<String, String> sorted = new TreeMap<>(parameters);
        String data = canonical(sorted);
        String signature = hmacSha512(secret, data);
        String query = encode(sorted) + "&vnp_SecureHash=" + signature;
        return baseUrl + (baseUrl.contains("?") ? "&" : "?") + query;
    }

    public static boolean verify(Map<String, String> parameters, String secret) {
        String supplied = parameters.get("vnp_SecureHash");
        if (supplied == null || supplied.isBlank()) return false;
        TreeMap<String, String> signedFields = new TreeMap<>();
        parameters.forEach((key, value) -> {
            if (key.startsWith("vnp_") && !"vnp_SecureHash".equals(key)
                    && !"vnp_SecureHashType".equals(key) && value != null) {
                signedFields.put(key, value);
            }
        });
        byte[] expected = hmacSha512(secret, canonical(signedFields)).getBytes(StandardCharsets.US_ASCII);
        byte[] actual = supplied.toLowerCase(java.util.Locale.ROOT).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, actual);
    }

    private static String canonical(TreeMap<String, String> fields) {
        StringBuilder result = new StringBuilder();
        fields.forEach((key, value) -> {
            if (!result.isEmpty()) result.append('&');
            result.append(encodePart(key)).append('=').append(encodePart(value));
        });
        return result.toString();
    }

    private static String encode(TreeMap<String, String> fields) {
        StringBuilder result = new StringBuilder();
        fields.forEach((key, value) -> {
            if (!result.isEmpty()) result.append('&');
            result.append(encodePart(key)).append('=').append(encodePart(value));
        });
        return result.toString();
    }

    private static String encodePart(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String hmacSha512(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte value : bytes) hex.append(String.format("%02x", value));
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Không tạo được chữ ký thanh toán VNPay.", e);
        }
    }
}
