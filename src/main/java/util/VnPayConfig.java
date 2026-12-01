
package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Loads VNPAY credentials from process environment/system properties or an ignored local file. */
public class VnPayConfig {
    private final String tmnCode;
    private final String hashSecret;
    private final String paymentUrl;
    private final String returnUrl;

    public VnPayConfig(String tmnCode, String hashSecret, String paymentUrl, String returnUrl) {
        this.tmnCode = tmnCode;
        this.hashSecret = hashSecret;
        this.paymentUrl = paymentUrl;
        this.returnUrl = returnUrl;
    }

    public String tmnCode() { return tmnCode; }
    public String hashSecret() { return hashSecret; }
    public String paymentUrl() { return paymentUrl; }
    public String returnUrl() { return returnUrl; }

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

        return new VnPayConfig(
                value("VNPAY_TMN_CODE", local),
                value("VNPAY_HASH_SECRET", local),
                first(value("VNPAY_PAYMENT_URL", local),
                        "https://sandbox.vnpaytest.vn/paymentv2/vpcpay.html"),
                value("VNPAY_RETURN_URL", local));
    }

    public void validate() {
        if (blank(tmnCode) || blank(hashSecret) || blank(paymentUrl) || blank(returnUrl)) {
            throw new IllegalStateException("Thiếu cấu hình VNPay. Hãy khai báo VNPAY_TMN_CODE, VNPAY_HASH_SECRET và VNPAY_RETURN_URL trong biến môi trường hoặc vnpay.properties local.");
        }
        if (!paymentUrl.startsWith("https://")) {
            throw new IllegalStateException("URL thanh toán VNPay phải dùng HTTPS.");
        }
    }

    private static String value(String key, Properties local) {
        return first(System.getenv(key), System.getProperty(key), local.getProperty(key));
    }

    private static String first(String... values) {
        for (String value : values) {
            if (!blank(value)) return value.trim();
        }
        return null;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
