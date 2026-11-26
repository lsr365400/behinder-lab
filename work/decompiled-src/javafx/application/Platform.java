/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.application;

import com.sun.javafx.application.PlatformImpl;
import com.sun.javafx.tk.Toolkit;
import java.util.Optional;
import javafx.application.ConditionalFeature;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.scene.input.KeyCode;

public final class Platform {
    private static ReadOnlyBooleanWrapper accessibilityActiveProperty;

    private Platform() {
    }

    public static void startup(Runnable runnable2) {
        PlatformImpl.startup(runnable2, true);
    }

    public static void runLater(Runnable runnable2) {
        PlatformImpl.runLater(runnable2);
    }

    public static void requestNextPulse() {
        Toolkit.getToolkit().requestNextPulse();
    }

    public static boolean isFxApplicationThread() {
        return PlatformImpl.isFxApplicationThread();
    }

    public static void exit() {
        PlatformImpl.exit();
    }

    public static void setImplicitExit(boolean bl) {
        PlatformImpl.setImplicitExit(bl);
    }

    public static boolean isImplicitExit() {
        return PlatformImpl.isImplicitExit();
    }

    public static boolean isSupported(ConditionalFeature conditionalFeature) {
        return PlatformImpl.isSupported(conditionalFeature);
    }

    public static Object enterNestedEventLoop(Object object) {
        return Toolkit.getToolkit().enterNestedEventLoop(object);
    }

    public static void exitNestedEventLoop(Object object, Object object2) {
        Toolkit.getToolkit().exitNestedEventLoop(object, object2);
    }

    public static Optional<Boolean> isKeyLocked(KeyCode keyCode) {
        Toolkit.getToolkit().checkFxUserThread();
        switch (keyCode) {
            case CAPS: 
            case NUM_LOCK: {
                break;
            }
            default: {
                throw new IllegalArgumentException("Invalid KeyCode");
            }
        }
        return Toolkit.getToolkit().isKeyLocked(keyCode);
    }

    public static boolean isNestedLoopRunning() {
        return Toolkit.getToolkit().isNestedLoopRunning();
    }

    public static boolean isAccessibilityActive() {
        return accessibilityActiveProperty == null ? false : accessibilityActiveProperty.get();
    }

    public static ReadOnlyBooleanProperty accessibilityActiveProperty() {
        if (accessibilityActiveProperty == null) {
            accessibilityActiveProperty = new ReadOnlyBooleanWrapper(Platform.class, "accessibilityActive");
            accessibilityActiveProperty.bind(PlatformImpl.accessibilityActiveProperty());
        }
        return accessibilityActiveProperty.getReadOnlyProperty();
    }
}

