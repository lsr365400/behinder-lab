import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
public class J {
    public static void main(String[] a) throws Exception {
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec("e45e329feb5d925b".getBytes("US-ASCII"), "AES"));
        byte[] e = c.doFinal(a.length > 0 ? a[0].getBytes("UTF-8") : "hello".getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : e) sb.append(String.format("%02x", b));
        System.out.println("java=" + sb);
    }
}
