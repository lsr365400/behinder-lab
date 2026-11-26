/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.asn1;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1Messages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ASN1UTF8String
extends ASN1Element {
    private static final long serialVersionUID = -2147537370903003997L;
    @NotNull
    private final String stringValue;

    public ASN1UTF8String(@Nullable String stringValue) {
        this(12, stringValue);
    }

    public ASN1UTF8String(byte type, @Nullable String stringValue) {
        this(type, stringValue, StaticUtils.getBytes(stringValue));
    }

    private ASN1UTF8String(byte type, @Nullable String stringValue, @NotNull byte[] encodedValue) {
        super(type, encodedValue);
        this.stringValue = stringValue == null ? "" : stringValue;
    }

    @NotNull
    public String stringValue() {
        return this.stringValue;
    }

    @NotNull
    public static ASN1UTF8String decodeAsUTF8String(@NotNull byte[] elementBytes) throws ASN1Exception {
        try {
            int valueStartPos = 2;
            int length = elementBytes[1] & 0x7F;
            if (length != elementBytes[1]) {
                int numLengthBytes = length;
                length = 0;
                for (int i = 0; i < numLengthBytes; ++i) {
                    length <<= 8;
                    length |= elementBytes[valueStartPos++] & 0xFF;
                }
            }
            if (elementBytes.length - valueStartPos != length) {
                throw new ASN1Exception(ASN1Messages.ERR_ELEMENT_LENGTH_MISMATCH.get(length, elementBytes.length - valueStartPos));
            }
            byte[] elementValue = new byte[length];
            System.arraycopy(elementBytes, valueStartPos, elementValue, 0, length);
            if (!StaticUtils.isValidUTF8(elementValue)) {
                throw new ASN1Exception(ASN1Messages.ERR_UTF_8_STRING_DECODE_VALUE_NOT_UTF_8.get());
            }
            return new ASN1UTF8String(elementBytes[0], StaticUtils.toUTF8String(elementValue), elementValue);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw ae;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new ASN1Exception(ASN1Messages.ERR_ELEMENT_DECODE_EXCEPTION.get(e), e);
        }
    }

    @NotNull
    public static ASN1UTF8String decodeAsUTF8String(@NotNull ASN1Element element) throws ASN1Exception {
        byte[] elementValue = element.getValue();
        if (!StaticUtils.isValidUTF8(elementValue)) {
            throw new ASN1Exception(ASN1Messages.ERR_UTF_8_STRING_DECODE_VALUE_NOT_UTF_8.get());
        }
        return new ASN1UTF8String(element.getType(), StaticUtils.toUTF8String(elementValue), elementValue);
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append(this.stringValue);
    }
}

