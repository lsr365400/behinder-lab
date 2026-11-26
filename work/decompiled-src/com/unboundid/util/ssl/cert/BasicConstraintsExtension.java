/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl.cert;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Integer;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.OID;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.cert.CertException;
import com.unboundid.util.ssl.cert.CertMessages;
import com.unboundid.util.ssl.cert.X509CertificateExtension;
import java.util.ArrayList;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class BasicConstraintsExtension
extends X509CertificateExtension {
    @NotNull
    public static final OID BASIC_CONSTRAINTS_OID = new OID("2.5.29.19");
    private static final long serialVersionUID = 7597324354728536247L;
    private final boolean isCA;
    @Nullable
    private final Integer pathLengthConstraint;

    BasicConstraintsExtension(boolean isCritical, boolean isCA, @Nullable Integer pathLengthConstraint) {
        super(BASIC_CONSTRAINTS_OID, isCritical, BasicConstraintsExtension.encodeValue(isCA, pathLengthConstraint));
        this.isCA = isCA;
        this.pathLengthConstraint = pathLengthConstraint;
    }

    BasicConstraintsExtension(@NotNull X509CertificateExtension extension) throws CertException {
        super(extension);
        try {
            boolean ca = false;
            Integer lengthConstraint = null;
            block6: for (ASN1Element e : ASN1Sequence.decodeAsSequence(extension.getValue()).elements()) {
                switch (e.getType()) {
                    case 1: {
                        ca = e.decodeAsBoolean().booleanValue();
                        continue block6;
                    }
                    case 2: {
                        lengthConstraint = e.decodeAsInteger().intValue();
                    }
                }
            }
            this.isCA = ca;
            this.pathLengthConstraint = lengthConstraint;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new CertException(CertMessages.ERR_BASIC_CONSTRAINTS_EXTENSION_CANNOT_PARSE.get(String.valueOf(extension), StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static byte[] encodeValue(boolean isCA, @Nullable Integer pathLengthConstraint) {
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(2);
        if (isCA) {
            elements.add(new ASN1Boolean(isCA));
        }
        if (pathLengthConstraint != null) {
            elements.add(new ASN1Integer(pathLengthConstraint));
        }
        return new ASN1Sequence(elements).encode();
    }

    public boolean isCA() {
        return this.isCA;
    }

    @Nullable
    public Integer getPathLengthConstraint() {
        return this.pathLengthConstraint;
    }

    @Override
    @NotNull
    public String getExtensionName() {
        return CertMessages.INFO_BASIC_CONSTRAINTS_EXTENSION_NAME.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("BasicConstraintsExtension(oid='");
        buffer.append(this.getOID());
        buffer.append("', isCritical=");
        buffer.append(this.isCritical());
        buffer.append(", isCA=");
        buffer.append(this.isCA);
        if (this.pathLengthConstraint != null) {
            buffer.append(", pathLengthConstraint=");
            buffer.append(this.pathLengthConstraint);
        }
        buffer.append(')');
    }
}

