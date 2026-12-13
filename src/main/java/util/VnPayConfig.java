package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.util.Properties;

/** Loads VNPAY credentials from process environment/system properties or an ignored local file. */
public record VnPayConfig(String tmnCode, String hashSecret, String paymentUrl, String returnUrl) {
    private static final String PUBLIC_RETURN_URL = "https://theroyal.website/vnpay/return";

    public static VnPayConfig load() {
        Properties local = new Properties();
        String fileName = first(System.getenv("VNPAY_CONFIG_FILE"), System.getProperty("VNPAY_CONFIG_FILE"));
        Path file = fileName == null || fileName.isBlank()
                ? Path.of(System.getProperty("user.dir", "."), "vnpay.properties")
                : Path.of(fileName);
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                local.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Không đọc được file cấu hình VNPay: " + file, e);
            }
        } else {
            try (InputStream in = VnPayConfig.class.getClassLoader().getResourceAsStream("vnpay.properties")) {
                if (in != null) local.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Không đọc được src/main/resources/vnpay.properties.", e);
            }
        }

        String returnUrl = value("VNPAY_RETURN_URL", local);
        return new VnPayConfig(
                value("VNPAY_TMN_CODE", local),
                value("VNPAY_HASH_SECRET", local),
                first(value("VNPAY_PAYMENT_URL", local), "https://sandbox.vnpaytest.vn/paymentv2/vpcpay.html"),
                usePublicReturnUrlForTailnet(returnUrl));
    }

    public void validate() {
        if (blank(tmnCode) || blank(hashSecret) || blank(paymentUrl) || blank(returnUrl)) {
            throw new IllegalStateException("Thiếu cấu hình VNPay. Hãy khai báo VNPAY_TMN_CODE, VNPAY_HASH_SECRET và VNPAY_RETURN_URL trong biến môi trường hoặc vnpay.properties local.");
        }
        if (!paymentUrl.startsWith("https://")) {
            throw new IllegalStateException("URL thanh toán VNPay phải dùng HTTPS.");
        }
        if (!returnUrl.startsWith("https://")) {
            throw new IllegalStateException("URL trả kết quả VNPay phải là địa chỉ HTTPS công khai.");
        }
    }

    private static String usePublicReturnUrlForTailnet(String configuredUrl) {
        if (blank(configuredUrl)) return configuredUrl;
        try {
            String host = URI.create(configuredUrl).getHost();
            if (host != null && host.toLowerCase(java.util.Locale.ROOT).endsWith(".ts.net")) {
                return PUBLIC_RETURN_URL;
            }
        } catch (IllegalArgumentException ignored) {
            // Leave validation to report malformed non-tailnet URLs as configured.
        }
        return configuredUrl;
    }

    private static String value(String key, Properties local) {
        return first(System.getenv(key), System.getProperty(key), local.getProperty(key));
    }

    private static String first(String... values) {
        for (String value : values) if (!blank(value)) return value.trim();
        return null;
    }

    private static boolean blank(String value) { return value == null || value.isBlank(); }
}
