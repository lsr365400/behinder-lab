/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.AbstractCTypeInfoImpl;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.xml.internal.xsom.XSComponent;
import javax.xml.bind.annotation.XmlTransient;
import org.xml.sax.Locator;

abstract class AbstractCElement
extends AbstractCTypeInfoImpl
implements CElement {
    @XmlTransient
    private final Locator locator;
    private boolean isAbstract;

    protected AbstractCElement(Model model, XSComponent source2, Locator locator, CCustomizations customizations) {
        super(model, source2, customizations);
        this.locator = locator;
    }

    @Override
    public Locator getLocator() {
        return this.locator;
    }

    @Override
    public boolean isAbstract() {
        return this.isAbstract;
    }

    @Override
    public void setAbstract() {
        this.isAbstract = true;
    }
}

