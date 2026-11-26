/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.ldap.sdk.unboundidds.controls.PasswordUpdateBehaviorRequestControl;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class PasswordUpdateBehaviorRequestControlProperties
implements Serializable {
    private static final long serialVersionUID = -529840713192839805L;
    @Nullable
    private Boolean allowPreEncodedPassword;
    @Nullable
    private Boolean ignoreMinimumPasswordAge;
    @Nullable
    private Boolean ignorePasswordHistory;
    @Nullable
    private Boolean isSelfChange;
    @Nullable
    private Boolean mustChangePassword;
    @Nullable
    private Boolean skipPasswordValidation;
    @Nullable
    private String passwordStorageScheme;

    public PasswordUpdateBehaviorRequestControlProperties() {
        this.isSelfChange = null;
        this.allowPreEncodedPassword = null;
        this.skipPasswordValidation = null;
        this.ignorePasswordHistory = null;
        this.ignoreMinimumPasswordAge = null;
        this.passwordStorageScheme = null;
        this.mustChangePassword = null;
    }

    public PasswordUpdateBehaviorRequestControlProperties(@NotNull PasswordUpdateBehaviorRequestControl control) {
        this.isSelfChange = control.getIsSelfChange();
        this.allowPreEncodedPassword = control.getAllowPreEncodedPassword();
        this.skipPasswordValidation = control.getSkipPasswordValidation();
        this.ignorePasswordHistory = control.getIgnorePasswordHistory();
        this.ignoreMinimumPasswordAge = control.getIgnoreMinimumPasswordAge();
        this.passwordStorageScheme = control.getPasswordStorageScheme();
        this.mustChangePassword = control.getMustChangePassword();
    }

    @Nullable
    public Boolean getIsSelfChange() {
        return this.isSelfChange;
    }

    public void setIsSelfChange(@Nullable Boolean isSelfChange) {
        this.isSelfChange = isSelfChange;
    }

    @Nullable
    public Boolean getAllowPreEncodedPassword() {
        return this.allowPreEncodedPassword;
    }

    public void setAllowPreEncodedPassword(@Nullable Boolean allowPreEncodedPassword) {
        this.allowPreEncodedPassword = allowPreEncodedPassword;
    }

    @Nullable
    public Boolean getSkipPasswordValidation() {
        return this.skipPasswordValidation;
    }

    public void setSkipPasswordValidation(@Nullable Boolean skipPasswordValidation) {
        this.skipPasswordValidation = skipPasswordValidation;
    }

    @Nullable
    public Boolean getIgnorePasswordHistory() {
        return this.ignorePasswordHistory;
    }

    public void setIgnorePasswordHistory(@Nullable Boolean ignorePasswordHistory) {
        this.ignorePasswordHistory = ignorePasswordHistory;
    }

    @Nullable
    public Boolean getIgnoreMinimumPasswordAge() {
        return this.ignoreMinimumPasswordAge;
    }

    public void setIgnoreMinimumPasswordAge(@Nullable Boolean ignoreMinimumPasswordAge) {
        this.ignoreMinimumPasswordAge = ignoreMinimumPasswordAge;
    }

    @Nullable
    public String getPasswordStorageScheme() {
        return this.passwordStorageScheme;
    }

    public void setPasswordStorageScheme(@Nullable String passwordStorageScheme) {
        this.passwordStorageScheme = passwordStorageScheme;
    }

    @Nullable
    public Boolean getMustChangePassword() {
        return this.mustChangePassword;
    }

    public void setMustChangePassword(@Nullable Boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("PasswordUpdateBehaviorRequestControlProperties(");
        boolean appended = PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "isSelfChange", this.isSelfChange, false);
        appended = PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "allowPreEncodedPassword", this.allowPreEncodedPassword, appended);
        appended = PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "skipPasswordValidation", this.skipPasswordValidation, appended);
        appended = PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "ignorePasswordHistory", this.ignorePasswordHistory, appended);
        appended = PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "ignoreMinimumPasswordAge", this.ignoreMinimumPasswordAge, appended);
        appended = PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "passwordStorageScheme", this.passwordStorageScheme, appended);
        PasswordUpdateBehaviorRequestControlProperties.appendNameValuePair(buffer, "mustChangePassword", this.mustChangePassword, appended);
        buffer.append(')');
    }

    private static boolean appendNameValuePair(@NotNull StringBuilder buffer, @NotNull String propertyName, @Nullable Object propertyValue, boolean appendedPreviousPair) {
        if (propertyValue == null) {
            return appendedPreviousPair;
        }
        if (appendedPreviousPair) {
            buffer.append(", ");
        }
        buffer.append(propertyName);
        buffer.append('=');
        if (propertyValue instanceof Boolean) {
            buffer.append((Boolean)propertyValue);
        } else {
            buffer.append('\"');
            buffer.append(propertyValue);
            buffer.append('\"');
        }
        return true;
    }
}

