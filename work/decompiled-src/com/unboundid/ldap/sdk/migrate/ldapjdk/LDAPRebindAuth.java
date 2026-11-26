/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.migrate.ldapjdk;

import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class LDAPRebindAuth
implements Serializable {
    private static final long serialVersionUID = -844389460595019929L;
    @Nullable
    private final String dn;
    @Nullable
    private final String password;

    public LDAPRebindAuth(@Nullable String dn, @Nullable String password) {
        this.dn = dn;
        this.password = password;
    }

    @Nullable
    public String getDN() {
        return this.dn;
    }

    @Nullable
    public String getPassword() {
        return this.password;
    }
}

