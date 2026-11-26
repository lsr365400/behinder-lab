/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.util.reentrant;

import java.lang.ref.Reference;

public class ReentrantContext {
    byte usage = 0;
    Reference<? extends ReentrantContext> reference = null;
}

