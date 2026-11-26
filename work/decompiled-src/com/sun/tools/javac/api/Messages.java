/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import java.util.Locale;
import java.util.MissingResourceException;

public interface Messages {
    public void add(String var1) throws MissingResourceException;

    public String getLocalizedString(Locale var1, String var2, Object ... var3);
}

