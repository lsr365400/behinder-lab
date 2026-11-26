/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.iio;

import java.io.IOException;

public class ImageStorageException
extends IOException {
    private static final long serialVersionUID = 1L;

    public ImageStorageException(String string) {
        super(string);
    }

    public ImageStorageException(String string, Throwable throwable) {
        super(string);
        this.initCause(throwable);
    }
}

