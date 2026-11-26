/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.unboundidds.extensions.ChangelogBatchStartingPoint;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Date;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ChangeTimeStartingPoint
extends ChangelogBatchStartingPoint {
    static final byte TYPE = -124;
    private static final long serialVersionUID = 920153185766534528L;
    private final long changeTime;
    @NotNull
    private final String changeTimeString;

    public ChangeTimeStartingPoint(long changeTime) {
        this.changeTime = changeTime;
        this.changeTimeString = StaticUtils.encodeGeneralizedTime(new Date(changeTime));
    }

    public long getChangeTime() {
        return this.changeTime;
    }

    @Override
    @NotNull
    public ASN1Element encode() {
        return new ASN1OctetString(-124, this.changeTimeString);
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ChangeTimeStartingPoint(time='");
        buffer.append(this.changeTimeString);
        buffer.append("')");
    }
}

