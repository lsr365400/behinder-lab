/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import jdk.Exported;

@Exported
public interface Scope {
    public Scope getEnclosingScope();

    public TypeElement getEnclosingClass();

    public ExecutableElement getEnclosingMethod();

    public Iterable<? extends Element> getLocalElements();
}

