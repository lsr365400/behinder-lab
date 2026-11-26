/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.glass.ui.mac;

import com.sun.glass.ui.CommonDialogs;
import com.sun.glass.ui.Window;
import java.io.File;
import java.security.AccessController;

final class MacCommonDialogs {
    MacCommonDialogs() {
    }

    private static native void _initIDs();

    private static native CommonDialogs.FileChooserResult _showFileOpenChooser(long var0, String var2, String var3, boolean var4, CommonDialogs.ExtensionFilter[] var5, int var6);

    private static native CommonDialogs.FileChooserResult _showFileSaveChooser(long var0, String var2, String var3, String var4, CommonDialogs.ExtensionFilter[] var5, int var6);

    private static native File _showFolderChooser(long var0, String var2, String var3);

    static CommonDialogs.FileChooserResult showFileChooser_impl(Window window, String string, String string2, String string3, int n, boolean bl, CommonDialogs.ExtensionFilter[] extensionFilterArray, int n2) {
        long l;
        long l2 = l = window != null ? window.getNativeWindow() : 0L;
        if (n == 0) {
            return MacCommonDialogs._showFileOpenChooser(l, string, string3, bl, extensionFilterArray, n2);
        }
        if (n == 1) {
            return MacCommonDialogs._showFileSaveChooser(l, string, string2, string3, extensionFilterArray, n2);
        }
        return null;
    }

    static File showFolderChooser_impl(Window window, String string, String string2) {
        long l = window != null ? window.getNativeWindow() : 0L;
        return MacCommonDialogs._showFolderChooser(l, string, string2);
    }

    static boolean isFileNSURLEnabled() {
        return AccessController.doPrivileged(() -> Boolean.getBoolean("glass.macosx.enableFileNSURL"));
    }

    static {
        MacCommonDialogs._initIDs();
    }
}

