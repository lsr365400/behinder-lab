/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;

public interface XSDeclaration
extends XSComponent {
    public String getTargetNamespace();

    public String getName();

    public boolean isAnonymous();

    public boolean isGlobal();

    public boolean isLocal();
}

