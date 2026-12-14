package in.gov.sikkim.grievance;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Random;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/** V11 weak cryptography and V13 predictable tokens. */
public final class Crypto {
    private Crypto() {}

    // V11: unsalted MD5 for passwords (CWE-328)
    public static String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(md.digest(s.getBytes()));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    // V11: DES in ECB mode with a fixed key (CWE-327)
    public static byte[] encryptIdNumber(String idNumber) throws Exception {
        Cipher c = Cipher.getInstance("DES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec("sikkim12".getBytes(), "DES"));
        return c.doFinal(idNumber.getBytes());
    }

    // V13: session tokens from java.util.Random seeded with the clock (CWE-330)
    public static String sessionToken() {
        return Long.toHexString(new Random(System.currentTimeMillis() / 1000).nextLong());
    }
}
