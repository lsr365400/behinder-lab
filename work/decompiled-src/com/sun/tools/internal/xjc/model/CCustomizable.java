/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.xml.internal.xsom.XSComponent;
import org.xml.sax.Locator;

public interface CCustomizable {
    public CCustomizations getCustomizations();

    public Locator getLocator();

    public XSComponent getSchemaComponent();
}

