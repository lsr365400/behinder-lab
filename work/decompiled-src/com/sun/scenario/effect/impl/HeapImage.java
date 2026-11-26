/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.scenario.effect.impl;

import com.sun.scenario.effect.Filterable;

public interface HeapImage
extends Filterable {
    public int getScanlineStride();

    public int[] getPixelArray();
}

