/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.glass.ui.gtk;

import com.sun.glass.ui.Application;
import com.sun.glass.ui.GlassRobot;
import com.sun.glass.ui.Screen;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;

final class GtkRobot
extends GlassRobot {
    GtkRobot() {
    }

    @Override
    public void create() {
    }

    @Override
    public void destroy() {
    }

    @Override
    public void keyPress(KeyCode keyCode) {
        Application.checkEventThread();
        this._keyPress(keyCode.getCode());
    }

    protected native void _keyPress(int var1);

    @Override
    public void keyRelease(KeyCode keyCode) {
        Application.checkEventThread();
        this._keyRelease(keyCode.getCode());
    }

    protected native void _keyRelease(int var1);

    public native void _mouseMove(int var1, int var2);

    @Override
    public void mouseMove(double d, double d2) {
        Application.checkEventThread();
        this._mouseMove((int)d, (int)d2);
    }

    @Override
    public void mousePress(MouseButton ... mouseButtonArray) {
        Application.checkEventThread();
        this._mousePress(GlassRobot.convertToRobotMouseButton(mouseButtonArray));
    }

    protected native void _mousePress(int var1);

    @Override
    public void mouseRelease(MouseButton ... mouseButtonArray) {
        Application.checkEventThread();
        this._mouseRelease(GlassRobot.convertToRobotMouseButton(mouseButtonArray));
    }

    protected native void _mouseRelease(int var1);

    @Override
    public void mouseWheel(int n) {
        Application.checkEventThread();
        this._mouseWheel(n);
    }

    protected native void _mouseWheel(int var1);

    @Override
    public double getMouseX() {
        Application.checkEventThread();
        return this._getMouseX();
    }

    protected native int _getMouseX();

    @Override
    public double getMouseY() {
        Application.checkEventThread();
        return this._getMouseY();
    }

    protected native int _getMouseY();

    @Override
    public Color getPixelColor(double d, double d2) {
        Application.checkEventThread();
        Screen screen = Screen.getMainScreen();
        d = (int)Math.floor((d + 0.5) * (double)screen.getPlatformScaleX());
        d2 = (int)Math.floor((d2 + 0.5) * (double)screen.getPlatformScaleY());
        int[] nArray = new int[1];
        this._getScreenCapture((int)d, (int)d2, 1, 1, nArray);
        return GlassRobot.convertFromIntArgb(nArray[0]);
    }

    protected native void _getScreenCapture(int var1, int var2, int var3, int var4, int[] var5);

    @Override
    public void getScreenCapture(int n, int n2, int n3, int n4, int[] nArray, boolean bl) {
        Application.checkEventThread();
        this._getScreenCapture(n, n2, n3, n4, nArray);
    }
}

