import net.rebeyond.behinder.core.CustomCryptor;
import net.rebeyond.behinder.utils.Utils;

public class ProbeGroup {
    public static void main(String[] a) throws Exception {
        String key = Utils.getKey("MyPass2026");
        for (int id : new int[]{39, 40, 41}) {
            try {
                CustomCryptor cc = new CustomCryptor(id, key);
                byte[] enc = cc.encrypt("PING".getBytes());
                byte[] dec = cc.decrypt(enc);
                System.out.println("id=" + id + " verify=" + cc.verify()
                        + " roundtrip=" + new String(dec)
                        + " (protoType=" + cc.getTransProtocol("jsp") + ")");
            } catch (Throwable t) {
                System.out.println("id=" + id + " ERR " + t);
            }
        }
    }
}
