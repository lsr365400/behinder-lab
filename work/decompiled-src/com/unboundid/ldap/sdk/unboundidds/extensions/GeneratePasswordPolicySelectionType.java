/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum GeneratePasswordPolicySelectionType {
    DEFAULT_POLICY(-128),
    PASSWORD_POLICY_DN(-127),
    TARGET_ENTRY_DN(-126);

    private final byte berType;

    private GeneratePasswordPolicySelectionType(byte type) {
        this.berType = type;
    }

    public byte getBERType() {
        return this.berType;
    }

    @Nullable
    public static GeneratePasswordPolicySelectionType forType(byte berType) {
        for (GeneratePasswordPolicySelectionType t2 : GeneratePasswordPolicySelectionType.values()) {
            if (t2.berType != berType) continue;
            return t2;
        }
        return null;
    }
}

