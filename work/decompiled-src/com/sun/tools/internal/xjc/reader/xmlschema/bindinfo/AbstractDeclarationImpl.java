/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.codemodel.internal.JCodeModel;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIDeclaration;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo;
import com.sun.xml.internal.bind.annotation.XmlLocation;
import com.sun.xml.internal.xsom.XSComponent;
import java.util.Collection;
import java.util.Collections;
import org.xml.sax.Locator;

abstract class AbstractDeclarationImpl
implements BIDeclaration {
    @XmlLocation
    Locator loc;
    protected BindInfo parent;
    private boolean isAcknowledged = false;

    @Deprecated
    protected AbstractDeclarationImpl(Locator loc) {
        this.loc = loc;
    }

    protected AbstractDeclarationImpl() {
    }

    @Override
    public Locator getLocation() {
        return this.loc;
    }

    @Override
    public void setParent(BindInfo p) {
        this.parent = p;
    }

    protected final XSComponent getOwner() {
        return this.parent.getOwner();
    }

    protected final BGMBuilder getBuilder() {
        return this.parent.getBuilder();
    }

    protected final JCodeModel getCodeModel() {
        return Ring.get(JCodeModel.class);
    }

    @Override
    public final boolean isAcknowledged() {
        return this.isAcknowledged;
    }

    @Override
    public void onSetOwner() {
    }

    @Override
    public Collection<BIDeclaration> getChildren() {
        return Collections.emptyList();
    }

    @Override
    public void markAsAcknowledged() {
        this.isAcknowledged = true;
    }
}

