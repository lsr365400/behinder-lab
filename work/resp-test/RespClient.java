import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class RespClient {
    public static void main(String[] a) throws Exception {
        String url = a[0], pass = a[1];
        byte[] md5 = MessageDigest.getInstance("MD5").digest(pass.getBytes("UTF-8"));
        StringBuilder hex = new StringBuilder();
        for (byte b : md5) hex.append(String.format("%02x", b));
        String key = hex.substring(0, 16);
        byte[] cls = Files.readAllBytes(Paths.get(a[2]));
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes("US-ASCII"), "AES"));
        byte[] body = Base64.getEncoder().encode(c.doFinal(cls));
        for (int i = 1; i <= 2; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.getOutputStream().write(body);
            int code = conn.getResponseCode();
            System.out.println("== req " + i + " status=" + code);
            for (String h : new String[]{"Server","Content-Type","Content-Length","Set-Cookie","Date"})
                System.out.println("   " + h + ": " + conn.getHeaderField(h));
            InputStream is = conn.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            int n; byte[] buf = new byte[4096];
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            String resp = new String(bo.toByteArray(), "US-ASCII");
            System.out.println("   bodyLen=" + resp.length() + " tail=[" + resp.substring(Math.max(0, resp.length()-6)) + "]");
            System.out.println("   body=" + resp);
        }
    }
}
