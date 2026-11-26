/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum ModifiablePasswordPolicyStateJSONField {
    PASSWORD_CHANGED_TIME("password-changed-time"),
    ACCOUNT_IS_DISABLED("account-is-disabled"),
    ACCOUNT_ACTIVATION_TIME("account-activation-time"),
    ACCOUNT_EXPIRATION_TIME("account-expiration-time"),
    ACCOUNT_IS_FAILURE_LOCKED("account-is-failure-locked"),
    PASSWORD_EXPIRATION_WARNED_TIME("password-expiration-warned-time"),
    MUST_CHANGE_PASSWORD("must-change-password");

    @NotNull
    private final String fieldName;

    private ModifiablePasswordPolicyStateJSONField(String fieldName) {
        this.fieldName = fieldName;
    }

    @NotNull
    public String getFieldName() {
        return this.fieldName;
    }

    @Nullable
    public static ModifiablePasswordPolicyStateJSONField forName(@NotNull String name) {
        try {
            String transformedName = StaticUtils.toUpperCase(name).replace('-', '_');
            return ModifiablePasswordPolicyStateJSONField.valueOf(transformedName);
        } catch (Exception e) {
            Debug.debugException(e);
            return null;
        }
    }

    @NotNull
    public String toString() {
        return this.fieldName;
    }
}

