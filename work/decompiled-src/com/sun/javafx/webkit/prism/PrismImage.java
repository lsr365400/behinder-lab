/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.webkit.prism;

import com.sun.prism.Graphics;
import com.sun.prism.Image;
import com.sun.webkit.graphics.WCImage;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.SampleModel;
import java.awt.image.SinglePixelPackedSampleModel;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.Base64;
import java.util.Iterator;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritablePixelFormat;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;

abstract class PrismImage
extends WCImage {
    PrismImage() {
    }

    abstract Image getImage();

    abstract Graphics getGraphics();

    abstract void draw(Graphics var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9);

    abstract void dispose();

    @Override
    public Object getPlatformImage() {
        return this.getImage();
    }

    @Override
    public void deref() {
        super.deref();
        if (!this.hasRefs()) {
            this.dispose();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    protected final byte[] toData(String string) {
        BufferedImage bufferedImage = this.toBufferedImage(string.equals("image/jpeg"));
        if (bufferedImage != null) {
            Iterator<ImageWriter> iterator2 = ImageIO.getImageWritersByMIMEType(string);
            while (iterator2.hasNext()) {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ImageWriter imageWriter = iterator2.next();
                try {
                    imageWriter.setOutput(ImageIO.createImageOutputStream(byteArrayOutputStream));
                    imageWriter.write(bufferedImage);
                } catch (IOException iOException) {}
                continue;
                finally {
                    imageWriter.dispose();
                    continue;
                }
                return byteArrayOutputStream.toByteArray();
            }
        }
        return null;
    }

    @Override
    protected final String toDataURL(String string) {
        byte[] byArray = this.toData(string);
        if (byArray != null) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("data:").append(string).append(";base64,");
            stringBuilder.append(Base64.getMimeEncoder().encodeToString(byArray));
            return stringBuilder.toString();
        }
        return null;
    }

    private static int getBestBufferedImageType(PixelFormat<?> pixelFormat) {
        switch (pixelFormat.getType()) {
            default: {
                return 3;
            }
            case BYTE_BGRA: 
            case INT_ARGB: {
                return 2;
            }
            case BYTE_RGB: {
                return 1;
            }
            case BYTE_INDEXED: 
        }
        return pixelFormat.isPremultiplied() ? 3 : 2;
    }

    private static WritablePixelFormat<IntBuffer> getAssociatedPixelFormat(BufferedImage bufferedImage) {
        switch (bufferedImage.getType()) {
            case 1: 
            case 3: {
                return PixelFormat.getIntArgbPreInstance();
            }
            case 2: {
                return PixelFormat.getIntArgbInstance();
            }
        }
        throw new InternalError("Failed to validate BufferedImage type");
    }

    private static BufferedImage fromFXImage(Image image, boolean bl) {
        int n = image.getWidth();
        int n2 = image.getHeight();
        int n3 = bl ? 1 : PrismImage.getBestBufferedImageType(image.getPlatformPixelFormat());
        BufferedImage bufferedImage = new BufferedImage(n, n2, n3);
        DataBufferInt dataBufferInt = (DataBufferInt)bufferedImage.getRaster().getDataBuffer();
        int[] nArray = dataBufferInt.getData();
        int n4 = bufferedImage.getRaster().getDataBuffer().getOffset();
        int n5 = 0;
        SampleModel sampleModel = bufferedImage.getRaster().getSampleModel();
        if (sampleModel instanceof SinglePixelPackedSampleModel) {
            n5 = ((SinglePixelPackedSampleModel)sampleModel).getScanlineStride();
        }
        WritablePixelFormat<IntBuffer> writablePixelFormat = PrismImage.getAssociatedPixelFormat(bufferedImage);
        image.getPixels(0, 0, n, n2, writablePixelFormat, nArray, n4, n5);
        return bufferedImage;
    }

    private BufferedImage toBufferedImage(boolean bl) {
        try {
            return PrismImage.fromFXImage(this.getImage(), bl);
        } catch (Exception exception) {
            exception.printStackTrace(System.err);
            return null;
        }
    }

    @Override
    public BufferedImage toBufferedImage() {
        return this.toBufferedImage(false);
    }
}

