/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.ReadOnlyEntry;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface MoveSubtreeListener {
    @Nullable
    public ReadOnlyEntry doPreAddProcessing(@NotNull ReadOnlyEntry var1);

    public void doPostAddProcessing(@NotNull ReadOnlyEntry var1);

    public void doPreDeleteProcessing(@NotNull DN var1);

    public void doPostDeleteProcessing(@NotNull DN var1);
}

