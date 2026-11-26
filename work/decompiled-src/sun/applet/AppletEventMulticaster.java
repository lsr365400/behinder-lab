/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import sun.applet.AppletEvent;
import sun.applet.AppletListener;

public class AppletEventMulticaster
implements AppletListener {
    private final AppletListener a;
    private final AppletListener b;

    public AppletEventMulticaster(AppletListener appletListener, AppletListener appletListener2) {
        this.a = appletListener;
        this.b = appletListener2;
    }

    @Override
    public void appletStateChanged(AppletEvent appletEvent) {
        this.a.appletStateChanged(appletEvent);
        this.b.appletStateChanged(appletEvent);
    }

    public static AppletListener add(AppletListener appletListener, AppletListener appletListener2) {
        return AppletEventMulticaster.addInternal(appletListener, appletListener2);
    }

    public static AppletListener remove(AppletListener appletListener, AppletListener appletListener2) {
        return AppletEventMulticaster.removeInternal(appletListener, appletListener2);
    }

    private static AppletListener addInternal(AppletListener appletListener, AppletListener appletListener2) {
        if (appletListener == null) {
            return appletListener2;
        }
        if (appletListener2 == null) {
            return appletListener;
        }
        return new AppletEventMulticaster(appletListener, appletListener2);
    }

    protected AppletListener remove(AppletListener appletListener) {
        if (appletListener == this.a) {
            return this.b;
        }
        if (appletListener == this.b) {
            return this.a;
        }
        AppletListener appletListener2 = AppletEventMulticaster.removeInternal(this.a, appletListener);
        AppletListener appletListener3 = AppletEventMulticaster.removeInternal(this.b, appletListener);
        if (appletListener2 == this.a && appletListener3 == this.b) {
            return this;
        }
        return AppletEventMulticaster.addInternal(appletListener2, appletListener3);
    }

    private static AppletListener removeInternal(AppletListener appletListener, AppletListener appletListener2) {
        if (appletListener == appletListener2 || appletListener == null) {
            return null;
        }
        if (appletListener instanceof AppletEventMulticaster) {
            return ((AppletEventMulticaster)appletListener).remove(appletListener2);
        }
        return appletListener;
    }
}

