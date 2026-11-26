/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.migrate.ldapjdk;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class LDAPInterruptedException
extends com.unboundid.ldap.sdk.migrate.ldapjdk.LDAPException {
    private static final long serialVersionUID = 7867903105944011998L;

    LDAPInterruptedException() {
        super(null, 88);
    }

    LDAPInterruptedException(@NotNull LDAPException ldapException) {
        super(ldapException);
    }
}

