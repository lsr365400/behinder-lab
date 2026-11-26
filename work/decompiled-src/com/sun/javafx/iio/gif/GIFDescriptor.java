/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.iio.gif;

import com.sun.javafx.iio.ImageFormatDescription;
import com.sun.javafx.iio.common.ImageDescriptor;

public class GIFDescriptor
extends ImageDescriptor {
    private static final String formatName = "GIF";
    private static final String[] extensions = new String[]{"gif"};
    private static final ImageFormatDescription.Signature[] signatures = new ImageFormatDescription.Signature[]{new ImageFormatDescription.Signature(71, 73, 70, 56, 55, 97), new ImageFormatDescription.Signature(71, 73, 70, 56, 57, 97)};
    private static final String[] mimeSubtypes = new String[]{"gif"};
    private static ImageDescriptor theInstance = null;

    private GIFDescriptor() {
        super(formatName, extensions, signatures, mimeSubtypes);
    }

    public static synchronized ImageDescriptor getInstance() {
        if (theInstance == null) {
            theInstance = new GIFDescriptor();
        }
        return theInstance;
    }
}

