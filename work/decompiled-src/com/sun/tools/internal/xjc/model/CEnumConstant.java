/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CCustomizable;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CEnumLeafInfo;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.xml.internal.bind.v2.model.core.EnumConstant;
import com.sun.xml.internal.xsom.XSComponent;
import org.xml.sax.Locator;

public final class CEnumConstant
implements EnumConstant<NType, NClass>,
CCustomizable {
    public final String name;
    public final String javadoc;
    private final String lexical;
    private CEnumLeafInfo parent;
    private final XSComponent source;
    private final CCustomizations customizations;
    private final Locator locator;

    public CEnumConstant(String name, String javadoc2, String lexical, XSComponent source2, CCustomizations customizations, Locator loc) {
        assert (name != null);
        this.name = name;
        this.javadoc = javadoc2;
        this.lexical = lexical;
        this.source = source2;
        this.customizations = customizations;
        this.locator = loc;
    }

    public CEnumLeafInfo getEnclosingClass() {
        return this.parent;
    }

    void setParent(CEnumLeafInfo parent) {
        this.parent = parent;
    }

    @Override
    public String getLexicalValue() {
        return this.lexical;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public XSComponent getSchemaComponent() {
        return this.source;
    }

    @Override
    public CCustomizations getCustomizations() {
        return this.customizations;
    }

    @Override
    public Locator getLocator() {
        return this.locator;
    }
}

