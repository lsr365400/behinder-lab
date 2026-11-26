/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.iio.common;

import com.sun.javafx.iio.ImageFormatDescription;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ImageDescriptor
implements ImageFormatDescription {
    private final String formatName;
    private final List<String> extensions;
    private final List<ImageFormatDescription.Signature> signatures;
    private final List<String> mimeSubtypes;

    public ImageDescriptor(String string, String[] stringArray, ImageFormatDescription.Signature[] signatureArray, String[] stringArray2) {
        this.formatName = string;
        this.extensions = Collections.unmodifiableList(Arrays.asList(stringArray));
        this.signatures = Collections.unmodifiableList(Arrays.asList(signatureArray));
        this.mimeSubtypes = Collections.unmodifiableList(Arrays.asList(stringArray2));
    }

    @Override
    public String getFormatName() {
        return this.formatName;
    }

    @Override
    public List<String> getExtensions() {
        return this.extensions;
    }

    @Override
    public List<ImageFormatDescription.Signature> getSignatures() {
        return this.signatures;
    }

    @Override
    public List<String> getMIMESubtypes() {
        return this.mimeSubtypes;
    }
}

