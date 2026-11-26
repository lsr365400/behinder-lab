/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public interface Accessible {
    public int modifiers();

    public boolean isPrivate();

    public boolean isPackagePrivate();

    public boolean isProtected();

    public boolean isPublic();
}

