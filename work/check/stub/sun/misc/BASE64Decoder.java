package sun.misc;

/** 仅用于离线编译校验的桩：JDK8 的 sun.misc.BASE64Decoder 在 JDK17 不存在 */
public class BASE64Decoder {
    public byte[] decodeBuffer(String s) throws java.io.IOException {
        return s.getBytes("UTF-8");
    }
}
