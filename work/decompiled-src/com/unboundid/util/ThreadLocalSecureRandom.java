/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.CryptoHelper;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.security.SecureRandom;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ThreadLocalSecureRandom {
    @NotNull
    private static final ThreadLocal<SecureRandom> INSTANCES = new ThreadLocal();

    private ThreadLocalSecureRandom() {
    }

    @NotNull
    public static SecureRandom get() {
        SecureRandom random = INSTANCES.get();
        if (random == null) {
            random = CryptoHelper.getSecureRandom();
            INSTANCES.set(random);
        }
        return random;
    }
}

