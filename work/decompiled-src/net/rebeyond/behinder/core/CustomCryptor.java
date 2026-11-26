/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.core;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.ICrypt;
import net.rebeyond.behinder.dao.TransProtocolDao;
import net.rebeyond.behinder.entity.TransProtocol;
import net.rebeyond.behinder.utils.Utils;

public class CustomCryptor
extends ClassLoader
implements ICrypt {
    private TransProtocolDao transProtocolDao = new TransProtocolDao();
    private TransProtocol transProtocol;
    private TransProtocol localTransProtocol;
    private Map<String, TransProtocol> transProtocolMap = new HashMap<String, TransProtocol>();
    private String key;
    private Class encodeCls;
    private Class decodeCls;

    public Class getEncodeCls() throws Exception {
        if (this.encodeCls == null) {
            byte[] payload = Utils.getClassFromSourceCode(this.paddingCode(this.localTransProtocol.getEncode()));
            this.encodeCls = new CustomCryptor().define(payload);
        }
        return this.encodeCls;
    }

    public Class getDecodeCls() throws Exception {
        if (this.decodeCls == null) {
            byte[] payload = Utils.getClassFromSourceCode(this.paddingCode(this.localTransProtocol.getDecode()));
            this.decodeCls = new CustomCryptor().define(payload);
        }
        return this.decodeCls;
    }

    @Override
    public byte[] getDecodeClsBytes() throws Exception {
        byte[] payload = Utils.getClassFromSourceCode(this.paddingCode(this.localTransProtocol.getDecode()));
        payload[7] = 50;
        return payload;
    }

    @Override
    public boolean isCustomized() {
        return true;
    }

    public Class define(byte[] bytes) {
        return super.defineClass(bytes, 0, bytes.length);
    }

    public CustomCryptor(int transProtocolId, String key) throws Exception {
        this.transProtocol = this.transProtocolDao.findTransProtocolById(transProtocolId);
        this.key = key;
        this.transProtocol.setCryptor(this);
        List<TransProtocol> transProtocolList = this.transProtocolDao.findTransProtocolsById(transProtocolId);
        for (TransProtocol transProtocol : transProtocolList) {
            transProtocol.setCryptor(this);
            this.transProtocolMap.put(transProtocol.getType(), transProtocol);
            if (!transProtocol.getType().equals("jsp")) continue;
            this.localTransProtocol = transProtocol;
        }
        if (!this.verify()) {
            // empty if block
        }
    }

    public CustomCryptor() {
    }

    @Override
    public byte[] encrypt(byte[] clearContent) throws Exception {
        Class encodeCls = this.getEncodeCls();
        Method encodeMethod = encodeCls.getDeclaredMethod("Encrypt", byte[].class);
        encodeMethod.setAccessible(true);
        byte[] result = (byte[])encodeMethod.invoke(encodeCls.newInstance(), new Object[]{clearContent});
        return result;
    }

    @Override
    public byte[] encryptCompatible(byte[] clearContent) throws Exception {
        byte[] raw = this.key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(1, skeySpec);
        byte[] encrypted = cipher.doFinal(clearContent);
        encrypted = Utils.mergeBytes(Base64.getEncoder().encode(encrypted), "\n".getBytes());
        return encrypted;
    }

    @Override
    public byte[] decryptCompatible(byte[] clearContent) throws Exception {
        clearContent = Base64.getDecoder().decode(clearContent);
        byte[] raw = this.key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, skeySpec);
        byte[] decrypted = cipher.doFinal(clearContent);
        return decrypted;
    }

    @Override
    public byte[] decrypt(byte[] decryptContent) throws Exception {
        Class decodeCls = this.getDecodeCls();
        Method decodeMethod = decodeCls.getDeclaredMethod("Decrypt", byte[].class);
        decodeMethod.setAccessible(true);
        byte[] result = (byte[])decodeMethod.invoke(decodeCls.newInstance(), new Object[]{decryptContent});
        return result;
    }

    @Override
    public boolean verify() {
        try {
            String clearContent = Utils.getRandomString(20);
            byte[] encryptContent = this.encrypt(clearContent.getBytes());
            byte[] decryptContent = this.decrypt(encryptContent);
            if (Arrays.equals(clearContent.getBytes(), decryptContent)) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public TransProtocol getTransProtocol(String type) {
        return this.transProtocolMap.get(type);
    }

    public String getKey() {
        return this.key;
    }

    private String paddingCode(String fuctionCode) {
        String k = (this.key != null) ? this.key : "e45e329feb5d925b";
        return String.format(Constants.JAVA_CODE_TEMPLATE_SHORT, fuctionCode.replace("__KEY__", k));
    }

    public static void main(String[] args2) throws Exception {
    }
}

