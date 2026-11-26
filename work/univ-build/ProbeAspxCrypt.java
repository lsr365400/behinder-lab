import net.rebeyond.behinder.core.LegacyCryptor;
import net.rebeyond.behinder.utils.Utils;

public class ProbeAspxCrypt {
    public static void main(String[] a) throws Exception {
        String key = Utils.getKey("rebeyond");
        System.out.println("key=" + key + " len=" + key.length());
        LegacyCryptor lc = new LegacyCryptor("aspx", 0, key);
        System.out.println("transProtocol(aspx)=" + (lc.getTransProtocol("aspx") == null ? "null" : lc.getTransProtocol("aspx").getId()));
        try {
            byte[] enc = lc.encrypt("hello".getBytes());
            System.out.println("encrypt OK len=" + enc.length);
            byte[] dec = lc.decrypt(enc);
            System.out.println("decrypt OK -> " + new String(dec));
        } catch (Throwable t) {
            Throwable c = t; while (c.getCause() != null) c = c.getCause();
            System.out.println("ERR " + t + " / root " + c);
        }
    }
}
