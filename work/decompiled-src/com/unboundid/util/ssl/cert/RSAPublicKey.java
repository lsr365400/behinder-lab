/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl.cert;

import com.unboundid.asn1.ASN1BigInteger;
import com.unboundid.asn1.ASN1BitString;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.cert.CertException;
import com.unboundid.util.ssl.cert.CertMessages;
import com.unboundid.util.ssl.cert.DecodedPublicKey;
import java.math.BigInteger;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RSAPublicKey
extends DecodedPublicKey {
    private static final long serialVersionUID = 1837190736740174338L;
    @NotNull
    private final BigInteger modulus;
    @NotNull
    private final BigInteger publicExponent;

    RSAPublicKey(@NotNull BigInteger modulus, @NotNull BigInteger publicExponent) {
        this.modulus = modulus;
        this.publicExponent = publicExponent;
    }

    RSAPublicKey(@NotNull ASN1BitString subjectPublicKey) throws CertException {
        try {
            byte[] keyBytes = subjectPublicKey.getBytes();
            ASN1Element[] keyElements = ASN1Sequence.decodeAsSequence(keyBytes).elements();
            this.modulus = keyElements[0].decodeAsBigInteger().getBigIntegerValue();
            this.publicExponent = keyElements[1].decodeAsBigInteger().getBigIntegerValue();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new CertException(CertMessages.ERR_RSA_PUBLIC_KEY_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    ASN1BitString encode() {
        ASN1Sequence publicKeySequence = new ASN1Sequence(new ASN1BigInteger(this.modulus), new ASN1BigInteger(this.publicExponent));
        boolean[] bits = ASN1BitString.getBitsForBytes(publicKeySequence.encode());
        return new ASN1BitString(bits);
    }

    @NotNull
    public BigInteger getModulus() {
        return this.modulus;
    }

    @NotNull
    public BigInteger getPublicExponent() {
        return this.publicExponent;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("RSAPublicKey(modulus=");
        StaticUtils.toHex(this.modulus.toByteArray(), ":", buffer);
        buffer.append(", publicExponent=");
        StaticUtils.toHex(this.publicExponent.toByteArray(), ":", buffer);
        buffer.append(')');
    }
}

