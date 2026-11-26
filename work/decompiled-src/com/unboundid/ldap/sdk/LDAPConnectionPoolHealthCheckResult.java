/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class LDAPConnectionPoolHealthCheckResult
implements Serializable {
    private static final long serialVersionUID = -7312002973891471180L;
    private final int numDefunct;
    private final int numExamined;
    private final int numExpired;

    LDAPConnectionPoolHealthCheckResult(int numExamined, int numExpired, int numDefunct) {
        this.numExamined = numExamined;
        this.numExpired = numExpired;
        this.numDefunct = numDefunct;
    }

    public int getNumExamined() {
        return this.numExamined;
    }

    public int getNumExpired() {
        return this.numExpired;
    }

    public int getNumDefunct() {
        return this.numDefunct;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("LDAPConnectionPoolHealthCheckResult(numExamined=");
        buffer.append(this.numExamined);
        buffer.append(", numExpired=");
        buffer.append(this.numExpired);
        buffer.append(", numDefunct=");
        buffer.append(this.numDefunct);
        buffer.append(')');
    }
}

