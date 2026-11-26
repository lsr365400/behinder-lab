/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.iio;

import com.sun.javafx.PlatformUtil;
import com.sun.javafx.iio.ImageFormatDescription;
import com.sun.javafx.iio.ImageFrame;
import com.sun.javafx.iio.ImageLoadListener;
import com.sun.javafx.iio.ImageLoader;
import com.sun.javafx.iio.ImageLoaderFactory;
import com.sun.javafx.iio.ImageStorageException;
import com.sun.javafx.iio.bmp.BMPImageLoaderFactory;
import com.sun.javafx.iio.common.ImageTools;
import com.sun.javafx.iio.gif.GIFImageLoaderFactory;
import com.sun.javafx.iio.ios.IosImageLoaderFactory;
import com.sun.javafx.iio.jpeg.JPEGImageLoaderFactory;
import com.sun.javafx.iio.png.PNGImageLoaderFactory;
import com.sun.javafx.logging.PlatformLogger;
import com.sun.javafx.util.DataURI;
import com.sun.javafx.util.Logging;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ImageStorage {
    private final HashMap<ImageFormatDescription.Signature, ImageLoaderFactory> loaderFactoriesBySignature;
    private final HashMap<String, ImageLoaderFactory> loaderFactoriesByMimeSubtype;
    private final ImageLoaderFactory[] loaderFactories = isIOS ? new ImageLoaderFactory[]{IosImageLoaderFactory.getInstance()} : new ImageLoaderFactory[]{GIFImageLoaderFactory.getInstance(), JPEGImageLoaderFactory.getInstance(), PNGImageLoaderFactory.getInstance(), BMPImageLoaderFactory.getInstance()};
    private int maxSignatureLength;
    private static final boolean isIOS = PlatformUtil.isIOS();

    public static ImageStorage getInstance() {
        return InstanceHolder.INSTANCE;
    }

    public ImageStorage() {
        this.loaderFactoriesBySignature = new HashMap(this.loaderFactories.length);
        this.loaderFactoriesByMimeSubtype = new HashMap(this.loaderFactories.length);
        for (int i = 0; i < this.loaderFactories.length; ++i) {
            this.addImageLoaderFactory(this.loaderFactories[i]);
        }
    }

    public ImageFormatDescription[] getSupportedDescriptions() {
        ImageFormatDescription[] imageFormatDescriptionArray = new ImageFormatDescription[this.loaderFactories.length];
        for (int i = 0; i < this.loaderFactories.length; ++i) {
            imageFormatDescriptionArray[i] = this.loaderFactories[i].getFormatDescription();
        }
        return imageFormatDescriptionArray;
    }

    public int getNumBands(ImageType imageType) {
        int n = -1;
        switch (imageType) {
            case GRAY: 
            case PALETTE: 
            case PALETTE_ALPHA: 
            case PALETTE_ALPHA_PRE: 
            case PALETTE_TRANS: {
                n = 1;
                break;
            }
            case GRAY_ALPHA: 
            case GRAY_ALPHA_PRE: {
                n = 2;
                break;
            }
            case RGB: {
                n = 3;
                break;
            }
            case RGBA: 
            case RGBA_PRE: {
                n = 4;
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown ImageType " + imageType);
            }
        }
        return n;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void addImageLoaderFactory(ImageLoaderFactory imageLoaderFactory) {
        ImageFormatDescription imageFormatDescription = imageLoaderFactory.getFormatDescription();
        for (ImageFormatDescription.Signature object : imageFormatDescription.getSignatures()) {
            this.loaderFactoriesBySignature.put(object, imageLoaderFactory);
        }
        for (String string : imageFormatDescription.getMIMESubtypes()) {
            this.loaderFactoriesByMimeSubtype.put(string.toLowerCase(), imageLoaderFactory);
        }
        Class<ImageStorage> clazz = ImageStorage.class;
        synchronized (ImageStorage.class) {
            this.maxSignatureLength = -1;
            // ** MonitorExit[clazz] (shouldn't be in output)
            return;
        }
    }

    public ImageFrame[] loadAll(InputStream inputStream2, ImageLoadListener imageLoadListener, double d, double d2, boolean bl, float f, boolean bl2) throws ImageStorageException {
        ImageFrame[] imageFrameArray;
        block8: {
            ImageLoader imageLoader = null;
            imageFrameArray = null;
            try {
                imageLoader = isIOS ? IosImageLoaderFactory.getInstance().createImageLoader(inputStream2) : this.getLoaderBySignature(inputStream2, imageLoadListener);
                if (imageLoader != null) {
                    imageFrameArray = this.loadAll(imageLoader, d, d2, bl, f, bl2);
                    break block8;
                }
                throw new ImageStorageException("No loader for image data");
            } catch (ImageStorageException imageStorageException) {
                throw imageStorageException;
            } catch (IOException iOException) {
                throw new ImageStorageException(iOException.getMessage(), iOException);
            } finally {
                if (imageLoader != null) {
                    imageLoader.dispose();
                }
            }
        }
        return imageFrameArray;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ImageFrame[] loadAll(String string, ImageLoadListener imageLoadListener, double d, double d2, boolean bl, float f, boolean bl2) throws ImageStorageException {
        ImageFrame[] imageFrameArray;
        block24: {
            if (string == null || string.isEmpty()) {
                throw new ImageStorageException("URL can't be null or empty");
            }
            imageFrameArray = null;
            InputStream inputStream2 = null;
            ImageLoader imageLoader = null;
            try {
                float f2;
                block23: {
                    f2 = 1.0f;
                    try {
                        DataURI dataURI = DataURI.tryParse(string);
                        if (dataURI != null) {
                            if (!"image".equalsIgnoreCase(dataURI.getMimeType())) {
                                throw new IllegalArgumentException("Unexpected MIME type: " + dataURI.getMimeType());
                            }
                            ImageLoaderFactory imageLoaderFactory = this.loaderFactoriesByMimeSubtype.get(dataURI.getMimeSubtype().toLowerCase());
                            if (imageLoaderFactory == null) {
                                throw new IllegalArgumentException("Unsupported MIME subtype: image/" + dataURI.getMimeSubtype());
                            }
                            inputStream2 = new ByteArrayInputStream(dataURI.getData());
                            ImageLoader imageLoader2 = this.getLoaderBySignature(inputStream2, imageLoadListener);
                            if (imageLoader2 != null) {
                                PlatformLogger platformLogger;
                                boolean bl3;
                                boolean bl4 = bl3 = !imageLoaderFactory.getFormatDescription().getFormatName().equals(imageLoader2.getFormatDescription().getFormatName());
                                if (bl3 && (platformLogger = Logging.getJavaFXLogger()).isLoggable(PlatformLogger.Level.WARNING)) {
                                    platformLogger.warning(String.format("Image format '%s' does not match MIME type '%s/%s' in URI '%s'", imageLoader2.getFormatDescription().getFormatName(), dataURI.getMimeType(), dataURI.getMimeSubtype(), dataURI));
                                }
                                imageLoader = imageLoader2;
                            } else {
                                inputStream2.close();
                                inputStream2 = new ByteArrayInputStream(dataURI.getData());
                                imageLoader = imageLoaderFactory.createImageLoader(inputStream2);
                            }
                            break block23;
                        }
                        if (f >= 1.5f) {
                            try {
                                String string2 = ImageTools.getScaledImageName(string);
                                inputStream2 = ImageTools.createInputStream(string2);
                                f2 = 2.0f;
                            } catch (IOException iOException) {
                                // empty catch block
                            }
                        }
                        if (inputStream2 == null) {
                            inputStream2 = ImageTools.createInputStream(string);
                        }
                        imageLoader = isIOS ? IosImageLoaderFactory.getInstance().createImageLoader(inputStream2) : this.getLoaderBySignature(inputStream2, imageLoadListener);
                    } catch (Exception exception) {
                        throw new ImageStorageException(exception.getMessage(), exception);
                    }
                }
                if (imageLoader != null) {
                    imageFrameArray = this.loadAll(imageLoader, d, d2, bl, f2, bl2);
                    break block24;
                }
                throw new ImageStorageException("No loader for image data");
            } finally {
                if (imageLoader != null) {
                    imageLoader.dispose();
                }
                try {
                    if (inputStream2 != null) {
                        inputStream2.close();
                    }
                } catch (IOException iOException) {}
            }
        }
        return imageFrameArray;
    }

    private synchronized int getMaxSignatureLength() {
        if (this.maxSignatureLength < 0) {
            this.maxSignatureLength = 0;
            for (ImageFormatDescription.Signature signature : this.loaderFactoriesBySignature.keySet()) {
                int n = signature.getLength();
                if (this.maxSignatureLength >= n) continue;
                this.maxSignatureLength = n;
            }
        }
        return this.maxSignatureLength;
    }

    private ImageFrame[] loadAll(ImageLoader imageLoader, double d, double d2, boolean bl, float f, boolean bl2) throws ImageStorageException {
        ImageFrame[] imageFrameArray = null;
        ArrayList<ImageFrame> arrayList = new ArrayList<ImageFrame>();
        int n = 0;
        ImageFrame imageFrame = null;
        int n2 = (int)Math.round(d * (double)f);
        int n3 = (int)Math.round(d2 * (double)f);
        while (true) {
            try {
                imageFrame = imageLoader.load(n++, n2, n3, bl, bl2);
            } catch (Exception exception) {
                if (n > 1) break;
                throw new ImageStorageException(exception.getMessage(), exception);
            }
            if (imageFrame == null) break;
            imageFrame.setPixelScale(f);
            arrayList.add(imageFrame);
        }
        int n4 = arrayList.size();
        if (n4 > 0) {
            imageFrameArray = new ImageFrame[n4];
            arrayList.toArray(imageFrameArray);
        }
        return imageFrameArray;
    }

    private ImageLoader getLoaderBySignature(InputStream inputStream2, ImageLoadListener imageLoadListener) throws IOException {
        byte[] byArray = new byte[this.getMaxSignatureLength()];
        try {
            ImageTools.readFully(inputStream2, byArray);
        } catch (EOFException eOFException) {
            return null;
        }
        for (Map.Entry<ImageFormatDescription.Signature, ImageLoaderFactory> entry : this.loaderFactoriesBySignature.entrySet()) {
            if (!entry.getKey().matches(byArray)) continue;
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byArray);
            SequenceInputStream sequenceInputStream = new SequenceInputStream(byteArrayInputStream, inputStream2);
            ImageLoader imageLoader = entry.getValue().createImageLoader(sequenceInputStream);
            if (imageLoadListener != null) {
                imageLoader.addListener(imageLoadListener);
            }
            return imageLoader;
        }
        return null;
    }

    private static class InstanceHolder {
        static final ImageStorage INSTANCE = new ImageStorage();

        private InstanceHolder() {
        }
    }

    public static enum ImageType {
        GRAY,
        GRAY_ALPHA,
        GRAY_ALPHA_PRE,
        PALETTE,
        PALETTE_ALPHA,
        PALETTE_ALPHA_PRE,
        PALETTE_TRANS,
        RGB,
        RGBA,
        RGBA_PRE;

    }
}

