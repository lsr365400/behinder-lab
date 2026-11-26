/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.migrate.ldapjdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class LDAPExtendedOperation
implements Serializable {
    private static final long serialVersionUID = 9207085503424216431L;
    @Nullable
    private final byte[] value;
    @NotNull
    private final String oid;

    public LDAPExtendedOperation(@NotNull String id, @Nullable byte[] vals) {
        this.oid = id;
        this.value = vals;
    }

    public LDAPExtendedOperation(@NotNull ExtendedRequest extendedRequest) {
        this.oid = extendedRequest.getOID();
        ASN1OctetString v = extendedRequest.getValue();
        this.value = (byte[])(v == null ? null : v.getValue());
    }

    @NotNull
    public String getID() {
        return this.oid;
    }

    @Nullable
    public byte[] getValue() {
        return this.value;
    }

    @NotNull
    public final ExtendedRequest toExtendedRequest() {
        if (this.value == null) {
            return new ExtendedRequest(this.oid);
        }
        return new ExtendedRequest(this.oid, new ASN1OctetString(this.value));
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append("LDAPExtendedOperation(id=");
        buffer.append(this.oid);
        if (this.value != null) {
            buffer.append(", value=byte[");
            buffer.append(this.value.length);
            buffer.append(']');
        }
        buffer.append(')');
        return buffer.toString();
    }
}

