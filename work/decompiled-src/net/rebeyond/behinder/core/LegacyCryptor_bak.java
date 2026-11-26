/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.core;

import java.security.Key;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.ICrypt;
import net.rebeyond.behinder.entity.TransProtocol;

public class LegacyCryptor_bak
implements ICrypt {
    private String type;
    private int encryptType;
    private String key;
    private Class encodeCls;
    private Class decodeCls;

    public LegacyCryptor_bak(String type, int encryptType, String key) throws Exception {
        this.type = type;
        this.encryptType = encryptType;
        this.key = key;
    }

    @Override
    public byte[] encrypt(byte[] clearContent) throws Exception {
        if (this.type.equals("jsp")) {
            return this.encodeForJava(clearContent, this.key);
        }
        if (this.type.equals("php")) {
            return this.encodeForPhp(clearContent, this.key, this.encryptType);
        }
        if (this.type.equals("aspx")) {
            return this.encodeForCSharp(clearContent, this.key);
        }
        if (this.type.equals("asp")) {
            return this.encodeForAsp(clearContent, this.key);
        }
        throw new Exception("\u672a\u77e5\u811a\u672c\u7c7b\u578b");
    }

    @Override
    public byte[] decrypt(byte[] clearContent) throws Exception {
        if (this.type.equals("jsp")) {
            return this.decodeForJava(clearContent, this.key);
        }
        if (this.type.equals("php")) {
            return this.decodeForPhp(clearContent, this.key, this.encryptType);
        }
        if (this.type.equals("aspx")) {
            return this.decodeForCSharp(clearContent, this.key);
        }
        if (this.type.equals("asp")) {
            return this.decodeForAsp(clearContent, this.key);
        }
        throw new Exception("\u672a\u77e5\u811a\u672c\u7c7b\u578b");
    }

    @Override
    public boolean verify() throws Exception {
        return true;
    }

    @Override
    public byte[] encryptCompatible(byte[] clearContent) throws Exception {
        return new byte[0];
    }

    @Override
    public byte[] decryptCompatible(byte[] clearContent) throws Exception {
        return new byte[0];
    }

    @Override
    public TransProtocol getTransProtocol(String type) {
        return null;
    }

    @Override
    public byte[] getDecodeClsBytes() throws Exception {
        return new byte[0];
    }

    @Override
    public boolean isCustomized() {
        return false;
    }

    private byte[] encodeForJava(byte[] bs, String key) throws Exception {
        byte[] raw = key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(1, skeySpec);
        byte[] encrypted = cipher.doFinal(bs);
        return Base64.getEncoder().encode(encrypted);
    }

    private byte[] decodeForJava(byte[] bs, String key) throws Exception {
        int magicNum = LegacyCryptor_bak.getMagicNum(key);
        bs = Arrays.copyOfRange(bs, 0, bs.length - magicNum);
        byte[] raw = key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, skeySpec);
        byte[] decrypted = cipher.doFinal(bs);
        return decrypted;
    }

    private byte[] encodeForPhp(byte[] bs, String key, int encryptType) throws Exception {
        bs = ("assert|eval(base64_decode('" + new String(Base64.getEncoder().encodeToString(bs)) + "'));").getBytes();
        byte[] encrypted = null;
        if (encryptType == Constants.ENCRYPT_TYPE_AES) {
            byte[] raw = key.getBytes("utf-8");
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(1, (Key)skeySpec, new IvParameterSpec(new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
            encrypted = cipher.doFinal(bs);
        } else if (encryptType == Constants.ENCRYPT_TYPE_XOR) {
            encrypted = this.decodeForAsp(bs, key);
        }
        return Base64.getEncoder().encode(encrypted);
    }

    private byte[] decodeForPhp(byte[] bs, String key, int encryptType) throws Exception {
        byte[] decrypted = null;
        if (encryptType == Constants.ENCRYPT_TYPE_AES) {
            byte[] raw = key.getBytes("utf-8");
            bs = Base64.getDecoder().decode(bs);
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(2, (Key)skeySpec, new IvParameterSpec(new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
            decrypted = cipher.doFinal(bs);
        } else if (encryptType == Constants.ENCRYPT_TYPE_XOR) {
            decrypted = this.decodeForAsp(bs, key);
        }
        return decrypted;
    }

    private byte[] encodeForAsp(byte[] bs, String key) throws Exception {
        for (int i = 0; i < bs.length; ++i) {
            bs[i] = (byte)(bs[i] ^ key.getBytes()[i + 1 & 0xF]);
        }
        return bs;
    }

    public byte[] decodeForAsp(byte[] bs, String key) throws Exception {
        return this.encodeForAsp(bs, key);
    }

    private byte[] encodeForCSharp(byte[] bs, String key) throws Exception {
        byte[] raw = key.getBytes("utf-8");
        IvParameterSpec iv = new IvParameterSpec(raw);
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(1, (Key)skeySpec, iv);
        byte[] encrypted = cipher.doFinal(bs);
        return encrypted;
    }

    private byte[] decodeForCSharp(byte[] bs, String key) throws Exception {
        byte[] raw = key.getBytes("utf-8");
        IvParameterSpec iv = new IvParameterSpec(raw);
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(2, (Key)skeySpec, iv);
        byte[] decrypted = cipher.doFinal(bs);
        return decrypted;
    }

    private byte[] decodeForNative(byte[] bs, String key) throws Exception {
        bs = Base64.getDecoder().decode(bs);
        byte[] raw = key.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, skeySpec);
        byte[] decrypted = cipher.doFinal(bs);
        return decrypted;
    }

    private static int getMagicNum(String key) {
        int magicNum = Integer.parseInt(key.substring(0, 2), 16) % 16;
        return magicNum;
    }
}

