public class U2 {
    public boolean equals(Object obj) {
        try {
            Object resp = obj.getClass().getMethod("getResponse").invoke(obj);
            Object os = resp.getClass().getMethod("getOutputStream").invoke(resp);
            os.getClass().getMethod("write", byte[].class).invoke(os, (Object) "HELLO_OS".getBytes("UTF-8"));
            os.getClass().getMethod("flush").invoke(os);
        } catch (Throwable t) {
        }
        return true;
    }
}
