/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.CompareRequest;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
abstract class LDAPCompareOutputHandler {
    LDAPCompareOutputHandler() {
    }

    @NotNull
    String[] getHeaderLines() {
        return StaticUtils.NO_STRINGS;
    }

    @NotNull
    abstract String formatResult(@NotNull CompareRequest var1, @NotNull LDAPResult var2);
}

