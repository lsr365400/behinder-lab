/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Null;
import com.unboundid.ldap.sdk.unboundidds.extensions.ChangelogBatchStartingPoint;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class BeginningOfChangelogStartingPoint
extends ChangelogBatchStartingPoint {
    static final byte TYPE = -126;
    @NotNull
    private static final ASN1Null ENCODED_ELEMENT = new ASN1Null(-126);
    private static final long serialVersionUID = 8048301335476843820L;

    @Override
    @NotNull
    public ASN1Element encode() {
        return ENCODED_ELEMENT;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("BeginningOfChangelogStartingPoint()");
    }
}

