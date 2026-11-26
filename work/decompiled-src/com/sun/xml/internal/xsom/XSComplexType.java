/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSAttContainer;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSType;
import java.util.List;

public interface XSComplexType
extends XSType,
XSAttContainer {
    public boolean isAbstract();

    public boolean isFinal(int var1);

    public boolean isSubstitutionProhibited(int var1);

    public XSElementDecl getScope();

    public XSContentType getContentType();

    public XSContentType getExplicitContent();

    public boolean isMixed();

    @Override
    public XSComplexType getRedefinedBy();

    public List<XSComplexType> getSubtypes();

    public List<XSElementDecl> getElementDecls();
}

