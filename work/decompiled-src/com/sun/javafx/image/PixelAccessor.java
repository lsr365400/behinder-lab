/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.image;

import com.sun.javafx.image.PixelGetter;
import com.sun.javafx.image.PixelSetter;
import java.nio.Buffer;

public interface PixelAccessor<T extends Buffer>
extends PixelGetter<T>,
PixelSetter<T> {
}

