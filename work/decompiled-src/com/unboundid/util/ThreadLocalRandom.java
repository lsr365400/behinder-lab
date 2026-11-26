/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Random;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ThreadLocalRandom {
    @NotNull
    private static final Random SEED_RANDOM = new Random();
    @NotNull
    private static final ThreadLocal<Random> INSTANCES = new ThreadLocal();

    private ThreadLocalRandom() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    public static Random get() {
        Random r = INSTANCES.get();
        if (r == null) {
            long seed;
            Random random = SEED_RANDOM;
            synchronized (random) {
                seed = SEED_RANDOM.nextLong();
            }
            r = new Random(seed);
            INSTANCES.set(r);
        }
        return r;
    }
}

