import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.HexFormat;

// uruchom: java Generator.java [ile]
public class Generator {
    public static void main(String[] args) throws Exception {
        String secret = "3614b623302f60cbf31c6f0a67c8b815551989b0975e078ddc94b656bbd737c5";
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
        HexFormat hex = HexFormat.of().withUpperCase();
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < count; i++) {
            byte[] id = new byte[5];
            random.nextBytes(id);
            String part = hex.formatHex(id);
            String sig = hex.formatHex(mac.doFinal(part.getBytes("UTF-8")), 0, 5);
            System.out.println("LIME-" + part.substring(0, 5) + "-" + part.substring(5) + "-" + sig.substring(0, 5) + "-" + sig.substring(5));
        }
    }
}
