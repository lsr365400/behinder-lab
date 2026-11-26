/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo;
import java.util.Collection;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public interface BIDeclaration {
    public void setParent(BindInfo var1);

    public QName getName();

    public Locator getLocation();

    public void markAsAcknowledged();

    public boolean isAcknowledged();

    public void onSetOwner();

    public Collection<BIDeclaration> getChildren();
}

