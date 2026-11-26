/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.media.jfxmediaimpl.platform;

import com.sun.javafx.PlatformUtil;
import com.sun.media.jfxmedia.Media;
import com.sun.media.jfxmedia.MediaPlayer;
import com.sun.media.jfxmedia.MetadataParser;
import com.sun.media.jfxmedia.locator.Locator;
import com.sun.media.jfxmedia.logging.Logger;
import com.sun.media.jfxmediaimpl.HostUtils;
import com.sun.media.jfxmediaimpl.platform.Platform;
import com.sun.media.jfxmediaimpl.platform.java.JavaPlatform;
import java.lang.reflect.Method;
import java.security.AccessController;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class PlatformManager {
    private static String enabledPlatforms;
    private final List<Platform> platforms = new ArrayList<Platform>();

    private static void getPlatformSettings() {
        enabledPlatforms = System.getProperty("jfxmedia.platforms", "").toLowerCase();
    }

    private static boolean isPlatformEnabled(String string) {
        if (null == enabledPlatforms || enabledPlatforms.length() == 0) {
            return true;
        }
        return enabledPlatforms.indexOf(string.toLowerCase()) != -1;
    }

    public static PlatformManager getManager() {
        return PlatformManagerInitializer.globalInstance;
    }

    private PlatformManager() {
        Platform platform;
        if (PlatformManager.isPlatformEnabled("JavaPlatform") && null != (platform = JavaPlatform.getPlatformInstance())) {
            this.platforms.add(platform);
        }
        if (!HostUtils.isIOS() && PlatformManager.isPlatformEnabled("GSTPlatform") && null != (platform = this.getPlatformInstance("com.sun.media.jfxmediaimpl.platform.gstreamer.GSTPlatform"))) {
            this.platforms.add(platform);
        }
        if (HostUtils.isMacOSX() && PlatformManager.isPlatformEnabled("OSXPlatform") && null != (platform = this.getPlatformInstance("com.sun.media.jfxmediaimpl.platform.osx.OSXPlatform"))) {
            this.platforms.add(platform);
        }
        if (HostUtils.isIOS() && PlatformManager.isPlatformEnabled("IOSPlatform") && null != (platform = this.getPlatformInstance("com.sun.media.jfxmediaimpl.platform.ios.IOSPlatform"))) {
            this.platforms.add(platform);
        }
        if (Logger.canLog(1)) {
            StringBuilder stringBuilder = new StringBuilder("Enabled JFXMedia platforms: ");
            for (Platform platform2 : this.platforms) {
                stringBuilder.append("\n   - ");
                stringBuilder.append(platform2.getClass().getName());
            }
            Logger.logMsg(1, stringBuilder.toString());
        }
    }

    private Platform getPlatformInstance(String string) {
        try {
            Class<?> clazz = Class.forName(string);
            Method method = clazz.getDeclaredMethod("getPlatformInstance", null);
            Object object = method.invoke(null, null);
            return (Platform)object;
        } catch (Exception exception) {
            if (Logger.canLog(1)) {
                Logger.logMsg(1, "Failed to get platform instance for " + string + ". Exception: " + exception.getMessage());
            }
            return null;
        }
    }

    public synchronized void loadPlatforms() {
        Iterator<Platform> iterator2 = this.platforms.iterator();
        while (iterator2.hasNext()) {
            Platform platform = iterator2.next();
            if (platform.loadPlatform()) continue;
            if (Logger.canLog(1)) {
                Logger.logMsg(1, "Failed to load platform: " + platform);
            }
            iterator2.remove();
        }
    }

    public List<String> getSupportedContentTypes() {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!this.platforms.isEmpty()) {
            for (Platform platform : this.platforms) {
                String[] stringArray;
                if (Logger.canLog(1)) {
                    Logger.logMsg(1, "Getting content types from platform: " + platform);
                }
                if ((stringArray = platform.getSupportedContentTypes()) == null) continue;
                for (String string : stringArray) {
                    if (arrayList.contains(string)) continue;
                    arrayList.add(string);
                }
            }
        }
        return arrayList;
    }

    public List<String> getSupportedProtocols() {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!this.platforms.isEmpty()) {
            for (Platform platform : this.platforms) {
                String[] stringArray = platform.getSupportedProtocols();
                if (stringArray == null) continue;
                for (String string : stringArray) {
                    if (arrayList.contains(string)) continue;
                    arrayList.add(string);
                }
            }
        }
        if (PlatformUtil.isStaticBuild()) {
            arrayList.add("resource");
        }
        return arrayList;
    }

    public MetadataParser createMetadataParser(Locator locator) {
        for (Platform platform : this.platforms) {
            MetadataParser metadataParser = platform.createMetadataParser(locator);
            if (metadataParser == null) continue;
            return metadataParser;
        }
        return null;
    }

    public Media createMedia(Locator locator) {
        String string = locator.getContentType();
        String string2 = locator.getProtocol();
        for (Platform platform : this.platforms) {
            Media media;
            if (!platform.canPlayContentType(string) || !platform.canPlayProtocol(string2) || null == (media = platform.createMedia(locator))) continue;
            return media;
        }
        return null;
    }

    public MediaPlayer createMediaPlayer(Locator locator) {
        String string = locator.getContentType();
        String string2 = locator.getProtocol();
        for (Platform platform : this.platforms) {
            MediaPlayer mediaPlayer;
            if (!platform.canPlayContentType(string) || !platform.canPlayProtocol(string2) || null == (mediaPlayer = platform.createMediaPlayer(locator))) continue;
            return mediaPlayer;
        }
        return null;
    }

    static {
        Object object = AccessController.doPrivileged(() -> {
            PlatformManager.getPlatformSettings();
            return null;
        });
    }

    private static final class PlatformManagerInitializer {
        private static final PlatformManager globalInstance = new PlatformManager();

        private PlatformManagerInitializer() {
        }
    }
}

