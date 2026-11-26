/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSWildcard;
import java.util.Collection;
import java.util.Iterator;

public interface XSAttContainer
extends XSDeclaration {
    public XSWildcard getAttributeWildcard();

    public XSAttributeUse getAttributeUse(String var1, String var2);

    public Iterator<? extends XSAttributeUse> iterateAttributeUses();

    public Collection<? extends XSAttributeUse> getAttributeUses();

    public XSAttributeUse getDeclaredAttributeUse(String var1, String var2);

    public Iterator<? extends XSAttributeUse> iterateDeclaredAttributeUses();

    public Collection<? extends XSAttributeUse> getDeclaredAttributeUses();

    public Iterator<? extends XSAttGroupDecl> iterateAttGroups();

    public Collection<? extends XSAttGroupDecl> getAttGroups();
}

