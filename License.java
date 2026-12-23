package pl.limebomba;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class License {
    private static final String SECRET = "3614b623302f60cbf31c6f0a67c8b815551989b0975e078ddc94b656bbd737c5";

    // format: LIME-XXXXX-XXXXX-XXXXX-XXXXX
    public static boolean isValid(String key) {
        String k = key.trim().toUpperCase();
        if (!k.matches("LIME(-[0-9A-F]{5}){4}")) return false;
        String[] p = k.split("-");
        return MessageDigest.isEqual(sign(p[1] + p[2]).getBytes(StandardCharsets.UTF_8),
                (p[3] + p[4]).getBytes(StandardCharsets.UTF_8));
    }

    private static String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] out = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withUpperCase().formatHex(out, 0, 5);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
