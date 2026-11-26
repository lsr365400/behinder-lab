/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.ByteStringBuffer;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public interface LDIFRecord
extends Serializable {
    @NotNull
    public String getDN();

    @NotNull
    public DN getParsedDN() throws LDAPException;

    @NotNull
    public String[] toLDIF();

    @NotNull
    public String[] toLDIF(int var1);

    public void toLDIF(@NotNull ByteStringBuffer var1);

    public void toLDIF(@NotNull ByteStringBuffer var1, int var2);

    @NotNull
    public String toLDIFString();

    @NotNull
    public String toLDIFString(int var1);

    public void toLDIFString(@NotNull StringBuilder var1);

    public void toLDIFString(@NotNull StringBuilder var1, int var2);

    @NotNull
    public String toString();

    public void toString(@NotNull StringBuilder var1);
}

