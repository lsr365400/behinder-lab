import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;

public class Diag3 {
    static String bytesToHex(byte[] b) { StringBuilder sb = new StringBuilder(); for (byte v : b) sb.append(String.format("%02x", v)); return sb.toString(); }
    static byte[] hexDecode(String s) {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        for (int i = 0; i + 1 < s.length(); i += 2) {
            String p = s.substring(i, i + 2);
            if (!p.matches("[0-9a-fA-F]{2}")) break;
            bo.write(Integer.parseInt(p, 16));
        }
        return bo.toByteArray();
    }
    public static void main(String[] args) throws Exception {
        byte[] key = "e45e329feb5d925b".getBytes("US-ASCII");
        byte[] ziv = new byte[16];
        String resp = "b44661dd6bd4674702859bdf89fa9607cb06ec8d31bd7712b456a56e868b896b";
        byte[] y = hexDecode(resp);
        System.out.println("① y.len=" + y.length);
        Cipher c = Cipher.getInstance("AES/CBC/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(ziv));
        byte[] x = c.doFinal(y);
        System.out.println("② x=" + bytesToHex(x));
        String tStr = new String(x, "US-ASCII");
        System.out.println("② ascii.len=" + tStr.length() + " head=[" + tStr.substring(0, 8) + "]");
        byte[] bhx = hexDecode(tStr);
        System.out.println("③ bhx=[" + new String(bhx, "US-ASCII") + "]");
        byte[] out = hexDecode(new String(bhx, "US-ASCII"));
        System.out.println("④ OUT=[" + new String(out, "UTF-8") + "]");
    }
}
