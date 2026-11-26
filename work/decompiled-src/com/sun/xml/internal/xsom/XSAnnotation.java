/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import org.xml.sax.Locator;

public interface XSAnnotation {
    public Object getAnnotation();

    public Object setAnnotation(Object var1);

    public Locator getLocator();
}

