import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.json.JSONObject;

/** 已知明文 AES-ECB 探针：验证 JSP 壳解密链路 */
public class WireAesProbe {
    public static void main(String[] a) throws Exception {
        String url = a[0], key = a[1];
        byte[] pt = "CAFEBABE-TEST-1234567890".getBytes("UTF-8");
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(java.nio.charset.StandardCharsets.US_ASCII), "AES"));
        String body = Base64.getEncoder().encodeToString(c.doFinal(pt));
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST"); conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.getOutputStream().write(body.getBytes("UTF-8"));
        InputStream is = conn.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        int n; byte[] buf = new byte[4096];
        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
        String resp = new String(bo.toByteArray(), "UTF-8").trim();
        System.out.println("resp len=" + resp.length() + " head=" + resp.substring(0, Math.min(40, resp.length())));
        byte[] rb = Base64.getDecoder().decode(resp);
        Cipher d = Cipher.getInstance("AES/ECB/PKCS5Padding");
        d.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key.getBytes(java.nio.charset.StandardCharsets.US_ASCII), "AES"));
        String json = new String(d.doFinal(rb), "UTF-8");
        System.out.println("json=" + json);
        JSONObject j = new JSONObject(json);
        String msg = j.getString("msg");
        StringBuilder ex = new StringBuilder();
        for (byte b : pt) ex.append(String.format("%02X", b));
        String expected = ex.toString();
        System.out.println("msg=" + msg);
        System.out.println("expected=" + expected);
        System.out.println("MATCH=" + msg.trim().equalsIgnoreCase(expected.trim()));
    }
}
