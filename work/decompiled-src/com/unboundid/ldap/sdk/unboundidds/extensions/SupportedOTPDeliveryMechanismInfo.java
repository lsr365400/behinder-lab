/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SupportedOTPDeliveryMechanismInfo
implements Serializable {
    private static final long serialVersionUID = -6315998976212985213L;
    @Nullable
    private final Boolean isSupported;
    @NotNull
    private final String deliveryMechanism;
    @Nullable
    private final String recipientID;

    public SupportedOTPDeliveryMechanismInfo(@NotNull String deliveryMechanism, @Nullable Boolean isSupported, @Nullable String recipientID) {
        Validator.ensureNotNull(deliveryMechanism);
        this.deliveryMechanism = deliveryMechanism;
        this.isSupported = isSupported;
        this.recipientID = recipientID;
    }

    @NotNull
    public String getDeliveryMechanism() {
        return this.deliveryMechanism;
    }

    @Nullable
    public Boolean isSupported() {
        return this.isSupported;
    }

    @Nullable
    public String getRecipientID() {
        return this.recipientID;
    }

    public int hashCode() {
        int hc = this.deliveryMechanism.hashCode();
        if (this.isSupported == null) {
            hc += 2;
        } else if (this.isSupported.booleanValue()) {
            ++hc;
        }
        if (this.recipientID != null) {
            hc += this.recipientID.hashCode();
        }
        return hc;
    }

    public boolean equals(@Nullable Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SupportedOTPDeliveryMechanismInfo)) {
            return false;
        }
        SupportedOTPDeliveryMechanismInfo i = (SupportedOTPDeliveryMechanismInfo)o;
        if (!this.deliveryMechanism.equals(i.deliveryMechanism)) {
            return false;
        }
        if (this.isSupported == null ? i.isSupported != null : !this.isSupported.equals(i.isSupported)) {
            return false;
        }
        if (this.recipientID == null) {
            return i.recipientID == null;
        }
        return this.recipientID.equals(i.recipientID);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SupportedOTPDeliveryMechanismInfo(mechanism='");
        buffer.append(this.deliveryMechanism);
        buffer.append('\'');
        if (this.isSupported != null) {
            buffer.append(", isSupported=");
            buffer.append(this.isSupported);
        }
        if (this.recipientID != null) {
            buffer.append(", recipientID='");
            buffer.append(this.recipientID);
            buffer.append('\'');
        }
        buffer.append(')');
    }
}

